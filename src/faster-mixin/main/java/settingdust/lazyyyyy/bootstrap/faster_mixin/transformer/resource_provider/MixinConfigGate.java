package settingdust.lazyyyyy.bootstrap.faster_mixin.transformer.resource_provider;

import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.mixinstranslator.MixinsTranslator;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;
import org.objectweb.asm.tree.ClassNode;

import static org.objectweb.asm.Opcodes.ACC_STATIC;

@CTransformer(name = "org.spongepowered.asm.mixin.transformer.MixinConfig")
public final class MixinConfigGate {
    @CASM
    public static void transform(ClassNode target) throws ClassNotFoundException {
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

        // CASM runs in an isolated class. Resolve the annotations through the bootstrap jar’s loader.
        var loader = Class.forName("settingdust.lazyyyyy.bootstrap.faster_mixin.transformer.resource_provider.MixinConfigGate",
                false, Thread.currentThread().getContextClassLoader()).getClassLoader();
        var manager = new TransformerManager(new BasicClassProvider(loader));
        manager.setFailStrategy(FailStrategy.THROW);
        manager.addTransformerPreprocessor(new MixinsTranslator());
        manager.addTransformer("settingdust.lazyyyyy.bootstrap.faster_mixin.transformer.resource_provider.MixinConfigTransformer");

        var bytes = manager.transform(target.name.replace('/', '.'), ASMUtils.toStacklessBytes(target));
        Remapper.merge(target, ASMUtils.fromBytes(bytes));
    }
}
