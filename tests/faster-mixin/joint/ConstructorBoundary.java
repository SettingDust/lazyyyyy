import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.*;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.mixin.FabricUtil;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.injection.callback.CallbackInjector;
import org.spongepowered.asm.mixin.injection.code.InjectorTarget;
import org.spongepowered.asm.mixin.injection.points.BeforeFinalReturn;
import org.spongepowered.asm.mixin.injection.points.BeforeReturn;
import org.spongepowered.asm.mixin.injection.struct.CallbackInjectionInfo;
import org.spongepowered.asm.mixin.injection.struct.Constructor;
import org.spongepowered.asm.mixin.injection.struct.InjectionNodes;
import org.spongepowered.asm.mixin.injection.throwables.InvalidInjectionException;
import org.spongepowered.asm.mixin.transformer.MixinTargetContext;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Bytecode;

import static org.objectweb.asm.Opcodes.*;

/** Run in a fresh JVM for each classpath. Only the Mixin context and service are stubbed. */
public final class ConstructorBoundary {
    private static int errors;

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !Set.of("stock", "both").contains(args[0]))
            throw new IllegalArgumentException("Expected stock or both");
        boolean both = args[0].equals("both");
        var logger = proxy(ILogger.class, (o, m, a) -> {
            if (m.getName().equals("error")) errors++;
            return null;
        });
        var service = allocate(MixinService.class);
        set(null, "instance", service);
        set(service, "service", proxy(IMixinService.class, (o, m, a) -> m.getName().equals("getLogger") ? logger : null));
        int compat = FabricUtil.getCompatibility(proxy(IMixinConfig.class, (o, m, a) -> false));
        System.out.println(args[0] + " compat=" + compat);
        if (compat != (both ? FabricUtil.COMPATIBILITY_0_14_0 : 17005)) throw new AssertionError(compat);

        var owner = new ClassNode();
        owner.name = "Probe";
        var method = new MethodNode(ACC_PUBLIC, "<init>", "(Z)V", null, null);
        var ins = method.instructions;
        var last = new LabelNode();
        ins.add(new VarInsnNode(ALOAD, 0));
        ins.add(new MethodInsnNode(INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false));
        ins.add(new VarInsnNode(ILOAD, 1));
        ins.add(new JumpInsnNode(IFEQ, last));
        ins.add(new InsnNode(RETURN));
        ins.add(last);
        ins.add(new InsnNode(RETURN));

        var ctor = allocate(Constructor.class);
        set(ctor, "method", method);
        set(ctor, "insns", ins);
        set(ctor, "classNode", owner);
        set(ctor, "injectionNodes", new InjectionNodes());
        set(ctor, "delegateInitialiser", Bytecode.findDelegateInit(method, "java/lang/Object", owner.name));
        var target = allocate(InjectorTarget.class);
        set(target, "target", ctor);
        var info = allocate(CallbackInjectionInfo.class);
        set(info, "mixin", allocate(MixinTargetContext.class));
        var injector = allocate(CallbackInjector.class);
        set(injector, "info", info);
        set(injector, "cancellable", true);
        set(injector, "classNode", owner);
        set(injector, "methodNode", new MethodNode(0, "callback", "()V", null, null));
        var add = CallbackInjector.class.getDeclaredMethod("addTargetNode",
                InjectorTarget.class, List.class, AbstractInsnNode.class, Set.class);
        add.setAccessible(true);

        var returns = allocate(BeforeReturn.class);
        set(returns, "ordinal", -1);
        var tail = allocate(BeforeFinalReturn.class);
        var nodes = new ArrayList<AbstractInsnNode>();
        returns.find(method.desc, ins, nodes);
        if (!nodes.equals(List.of(ins.get(4), ins.getLast()))) throw new AssertionError("RETURN");
        nodes.clear();
        tail.find(method.desc, ins, nodes);
        if (!nodes.equals(List.of(ins.getLast()))) throw new AssertionError("TAIL");

        record Case(String name, int index, Set<?> nominators) {}
        for (var test : List.of(new Case("RETURN", 4, Set.of(returns)), new Case("RETURN", 6, Set.of(returns)),
                new Case("TAIL", 6, Set.of(tail)), new Case("ALOAD", 0, Set.of()),
                new Case("INVOKESPECIAL", 1, Set.of()), new Case("ILOAD", 2, Set.of()))) {
            var node = ins.get(test.index());
            var added = new ArrayList<InjectionNodes.InjectionNode>();
            boolean allow = both && node.getOpcode() == RETURN;
            int before = errors;
            String label = test.name() + " @" + test.index();
            try {
                add.invoke(injector, target, added, node, test.nominators());
                if (!allow || added.size() != 1 || errors != before + 1) throw new AssertionError(label);
                System.out.println(label + " allowed");
            } catch (InvocationTargetException e) {
                if (allow || !(e.getCause() instanceof InvalidInjectionException ex)
                        || !ex.getMessage().contains("Found cancellable") || errors != before) throw e;
                System.out.println(label + " rejected " + ex);
            }
        }
    }

    // Skip constructors that require a running Mixin environment.
    private static <T> T allocate(Class<T> type) throws Exception {
        var unsafe = Class.forName("sun.misc.Unsafe");
        var field = unsafe.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(unsafe.getMethod("allocateInstance", Class.class).invoke(field.get(null), type));
    }

    private static void set(Object target, String name, Object value) throws Exception {
        for (Class<?> c = target == null ? MixinService.class : target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                var field = c.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // Inherited injector and target fields live on their base classes.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
