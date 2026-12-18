package settingdust.lazyyyyy.forge.service.transformer;

import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import org.objectweb.asm.tree.*;

import static org.objectweb.asm.Opcodes.*;

@CTransformer(name = "org.spongepowered.asm.mixin.injection.callback.CallbackInjector")
public final class ConstructorCallbackTransformer {
    @CASM
    public static void transform(ClassNode target) {
        for (var method : target.methods) {
            if (!method.name.equals("addTargetNode") || !method.desc.equals(
                    "(Lorg/spongepowered/asm/mixin/injection/code/InjectorTarget;Ljava/util/List;" +
                    "Lorg/objectweb/asm/tree/AbstractInsnNode;Ljava/util/Set;)V")) continue;

            for (var insn : method.instructions) {
                if (!(insn instanceof TypeInsnNode type) || type.getOpcode() != INSTANCEOF
                        || !type.desc.equals("org/spongepowered/asm/mixin/injection/struct/Constructor")) continue;
                if (!(type.getNext() instanceof JumpInsnNode skip) || skip.getOpcode() != IFEQ) continue;
                var next = skip.getNext();
                while (next != null && next.getOpcode() < 0) next = next.getNext();
                if (!(next instanceof TypeInsnNode error) || error.getOpcode() != NEW
                        || !error.desc.equals("org/spongepowered/asm/mixin/injection/throwables/InvalidInjectionException")) continue;

                // TAIL and RETURN both select a void return. Keep the original rejection
                // everywhere else, especially before the call to super().
                var reject = new LabelNode();
                var patch = new InsnList();
                patch.add(new VarInsnNode(ALOAD, 3));
                patch.add(new MethodInsnNode(INVOKEVIRTUAL, "org/objectweb/asm/tree/AbstractInsnNode", "getOpcode", "()I"));
                patch.add(new IntInsnNode(SIPUSH, RETURN));
                patch.add(new JumpInsnNode(IF_ICMPNE, reject));
                patch.add(new FieldInsnNode(GETSTATIC, target.name, "logger", "Lorg/spongepowered/asm/logging/ILogger;"));
                patch.add(new LdcInsnNode("Cancellable @Inject on constructor return in {}. Continuing for Forge compatibility."));
                patch.add(new InsnNode(ICONST_1));
                patch.add(new TypeInsnNode(ANEWARRAY, "java/lang/Object"));
                patch.add(new InsnNode(DUP));
                patch.add(new InsnNode(ICONST_0));
                patch.add(new VarInsnNode(ALOAD, 0));
                patch.add(new InsnNode(AASTORE));
                patch.add(new MethodInsnNode(INVOKEINTERFACE, "org/spongepowered/asm/logging/ILogger",
                        "error", "(Ljava/lang/String;[Ljava/lang/Object;)V", true));
                patch.add(new JumpInsnNode(GOTO, skip.label));
                patch.add(reject);
                method.instructions.insert(skip, patch);
                return;
            }
        }
    }
}
