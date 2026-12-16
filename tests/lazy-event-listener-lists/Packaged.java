import cpw.mods.jarhandling.SecureJar;
import net.minecraftforge.fml.loading.FMLPaths;
import settingdust.preloading_tricks.modlauncher.class_transform.ClassTransformLaunchPlugin;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.lang.instrument.Instrumentation;
import java.nio.file.Path;
import java.util.List;

public final class Packaged {
    private static Instrumentation instrumentation;

    public static void premain(String options, Instrumentation inst) {
        instrumentation = inst;
    }

    public static void main(String[] args) throws Exception {
        FMLPaths.loadAbsolutePaths(Path.of(".").toAbsolutePath());
        var bootstrap = new ClassTransformBootstrap(instrumentation);
        var manager = bootstrap.getTransformerManager();
        manager.hookInstrumentation(instrumentation);
        var jar = SecureJar.from(Path.of(args[1]));
        var manifest = jar.moduleDataProvider().getManifest().getMainAttributes();
        assert manifest.getValue("ClassTransformConfig") == null;
        var plugin = new ClassTransformLaunchPlugin();
        plugin.addResources(List.of(jar));
        assert manager.getRegisteredTransformer().isEmpty();
        var config = settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig.instance();
        config.load();
        settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists.ListenerListRegistration.register(config);
        var registered = manager.getRegisteredTransformer();
        System.out.println("SERVICE registration: " + registered);
        assert args[0].equals("vanilla") ? registered.isEmpty() : registered.equals(java.util.Set.of(
                "settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists.ListenerListGate"));
        ListenerListTest.main(args);
    }
}
