package settingdust.lazyyyyy.bootstrap.faster_mixin.transformer.resource_provider;

import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.utils.ASMUtils;
import org.objectweb.asm.tree.*;

import static org.objectweb.asm.Opcodes.*;

@CTransformer(name = "org.spongepowered.asm.mixin.transformer.MixinConfig")
public final class MixinConfigGate {
    @CASM
    public static void transform(ClassNode target) {
        final String source = "Lorg/spongepowered/asm/mixin/extensibility/IMixinConfigSource;";
        final String args = "(Ljava/lang/String;Lorg/spongepowered/asm/mixin/MixinEnvironment;";
        final String result = ")Lorg/spongepowered/asm/mixin/transformer/Config;";
        var field = ASMUtils.getField(target, "source", null);
        var create = ASMUtils.getMethod(target, "create", args + source + result);
        // Log4j can load Forge’s original 0.8.5 copy through AppClassLoader.
        if (field == null && create == null && ASMUtils.getMethod(target, "create", args + result) != null) return;

        var select = ASMUtils.getMethod(target, "onSelect", "()V");
        if (field == null || !source.equals(field.desc) || (field.access & ACC_STATIC) != 0
                || create == null || (create.access & ACC_STATIC) == 0
                || select == null || (select.access & ACC_STATIC) != 0
                || ASMUtils.getMethod(target, "getName", "()Ljava/lang/String;") == null) {
            throw new IllegalStateException("Unsupported MixinConfig resource source layout");
        }

        final String helpers = "settingdust/lazyyyyy/bootstrap/faster_mixin/resource_provider/";
        final String service = "org/spongepowered/asm/service/IMixinService";
        final String mapper = "org/spongepowered/asm/mixin/refmap/ReferenceMapper";
        MethodInsnNode configCall = null;
        MethodInsnNode refmapCall = null;
        for (var insn : create.instructions) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == INVOKEINTERFACE
                    && call.owner.equals(service) && call.name.equals("getResourceAsStream")
                    && call.desc.equals("(Ljava/lang/String;)Ljava/io/InputStream;")) configCall = call;
        }
        for (var insn : select.instructions) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == INVOKESTATIC
                    && call.owner.equals(mapper) && call.name.equals("read")
                    && call.desc.equals("(Ljava/lang/String;)L" + mapper + ";")) refmapCall = call;
        }
        if (configCall == null || refmapCall == null) {
            throw new IllegalStateException("Missing MixinConfig resource lookup");
        }

        // (service, path) -> (path, source, service). Source is the third static argument.
        create.instructions.insertBefore(configCall, new InsnNode(SWAP));
        create.instructions.insertBefore(configCall, new VarInsnNode(ALOAD, 2));
        create.instructions.insertBefore(configCall, new InsnNode(SWAP));
        create.instructions.set(configCall, new MethodInsnNode(INVOKESTATIC, helpers + "IResourceProvider",
                "getResourceAsStream", "(Ljava/lang/String;" + source + "L" + service + ";)Ljava/io/InputStream;", true));

        select.instructions.insertBefore(refmapCall, new VarInsnNode(ALOAD, 0));
        select.instructions.insertBefore(refmapCall, new FieldInsnNode(GETFIELD, target.name, "source", source));
        select.instructions.insertBefore(refmapCall, new VarInsnNode(ALOAD, 0));
        select.instructions.insertBefore(refmapCall, new MethodInsnNode(INVOKEVIRTUAL, target.name, "getName", "()Ljava/lang/String;"));
        select.instructions.set(refmapCall, new MethodInsnNode(INVOKESTATIC, helpers + "ReferenceMapperCreator",
                "read", "(Ljava/lang/String;" + source + "Ljava/lang/String;)L" + mapper + ";"));
    }
}
