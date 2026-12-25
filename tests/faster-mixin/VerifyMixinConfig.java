import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mixinstranslator.MixinsTranslator;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.util.TraceClassVisitor;

public class VerifyMixinConfig {
    private static final String TARGET = "org.spongepowered.asm.mixin.transformer.MixinConfig";
    private static final String HELPERS = "settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/";

    public static void main(String[] args) throws Exception {
        var provider = new BasicClassProvider(VerifyMixinConfig.class.getClassLoader());
        var manager = new TransformerManager(provider);
        manager.setFailStrategy(FailStrategy.THROW);
        manager.addTransformerPreprocessor(new MixinsTranslator());
        manager.addTransformer(args[0]);

        var bootstrap = new ClassNode();
        new ClassReader(provider.getClass("org.spongepowered.asm.launch.MixinBootstrap")).accept(bootstrap, ClassReader.SKIP_CODE);
        if (bootstrap.fields.stream().noneMatch(f -> f.name.equals("VERSION") && args[1].equals(f.value)))
            throw new AssertionError("Expected Mixin " + args[1]);

        var input = provider.getClass(TARGET);
        var output = manager.transform(TARGET, input);
        if (args[1].equals("0.8.5")) {
            if (output != null && !instructions(input).equals(instructions(output)))
                throw new AssertionError("Mixin 0.8.5 was modified");
            System.out.println("Mixin 0.8.5 unchanged");
            return;
        }

        var target = new ClassNode();
        new ClassReader(output).accept(target, 0);
        var calls = new ArrayList<String>();
        for (var method : target.methods) {
            for (var insn : method.instructions) {
                if (!(insn instanceof MethodInsnNode call)) continue;
                if (call.owner.equals(target.name) && call.name.startsWith("lazyyyyy$")) {
                    var handler = target.methods.stream()
                            .filter(m -> m.name.equals(call.name) && m.desc.equals(call.desc))
                            .findFirst().orElseThrow(() -> new AssertionError("Missing handler " + call.name));
                    for (var body : handler.instructions) {
                        if (body instanceof MethodInsnNode helper && helper.getOpcode() == Opcodes.INVOKESTATIC
                                && helper.owner.startsWith(HELPERS)) {
                            // ClassTransform appends the target method and a unique redirect suffix.
                            var name = handler.name.split("[$]", 3)[1];
                            calls.add(method.name + " -> " + name + " -> "
                                    + helper.owner.substring(HELPERS.length()) + "." + helper.name);
                        }
                    }
                }
                if ((method.name.equals("create") && call.owner.equals("org/spongepowered/asm/service/IMixinService")
                        && call.name.equals("getResourceAsStream"))
                        || (method.name.equals("onSelect") && call.owner.equals("org/spongepowered/asm/mixin/refmap/ReferenceMapper")
                        && call.name.equals("read")))
                    throw new AssertionError("Original call remains in " + method.name);
            }
        }
        calls.sort(null);
        if (!calls.equals(List.of(
                "create -> getResourceFromSource -> IResourceProvider.getResourceAsStream",
                "onSelect -> readFromSource -> ReferenceMapperCreator.read")))
            throw new AssertionError("Unexpected Mixin 0.8.7 redirects: " + calls);
        System.out.println("Mixin 0.8.7 redirects: " + calls);
    }

    // ClassTransform may reserialize an unchanged class and recompute its frames.
    private static String instructions(byte[] bytes) {
        var text = new StringWriter();
        new ClassReader(bytes).accept(new TraceClassVisitor(new PrintWriter(text)),
                ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
        return text.toString();
    }
}
