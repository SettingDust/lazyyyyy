package settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists;

import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.mappings.Remapper;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;

@CTransformer(name = "net.minecraftforge.eventbus.ListenerList")
public final class ListenerListGate {
    // The manifest has no conditional registration, and @CASM runs in ClassTransform’s loader.
    @CASM
    public static void transform(ClassNode target) throws ReflectiveOperationException {
        var loader = Thread.currentThread().getContextClassLoader();
        var type = Class.forName("settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig", true, loader);
        var config = type.getMethod("instance").invoke(null);
        type.getMethod("load").invoke(config);
        if (!(boolean) type.getMethod("isFeatureEnabled", String.class)
                .invoke(config, LazyyyyyEarlyConfig.LAZY_EVENT_LISTENER_LISTS)) return;
        install(target, loader);
    }

    private static void install(ClassNode target, ClassLoader loader) throws ClassNotFoundException {
        if (ASMUtils.getField(target, "lazyyyyy$slots", null) != null) return;
        var provider = new BasicClassProvider(loader);
        var annotations = ASMUtils.fromBytes(provider.getClass(
                "settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists.ListenerListTransformer"));
        // Forge’s private nested class cannot be named in source. CStub cannot emit NEW.
        var transformer = Remapper.remap(annotations.name + "$Slot", target.name + "$ListenerListInst", annotations);
        var manager = new TransformerManager(provider);
        manager.setFailStrategy(FailStrategy.THROW);
        manager.addTransformer(transformer);
        var bytes = manager.transform(target.name.replace('/', '.'), ASMUtils.toStacklessBytes(target));
        var result = ASMUtils.fromBytes(bytes);
        // CShadow can drop final, but cannot make existing fields volatile.
        for (var field : result.fields) {
            if (field.name.equals("lists") || field.name.equals("maxSize")) field.access |= Opcodes.ACC_VOLATILE;
        }
        Remapper.merge(target, result);
    }
}
