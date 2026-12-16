package settingdust.lazyyyyy.bootstrap.service;

import cpw.mods.modlauncher.api.IModuleLayerManager;
import settingdust.lazyyyyy.bootstrap.Lazyyyyy;
import settingdust.preloading_tricks.api.modlauncher.ModLauncherPreloadingCallbacks;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleInjector;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.LauncherAccessor;

import java.nio.file.Path;

public final class ModLauncherBoot {
    private ModLauncherBoot() {}

    public static void registerDependencySource(Path root) {
        ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES.register(
                manager -> manager.add(root, Lazyyyyy.ID + "_service"));
    }

    public static void inject(Path jar) {
        var layer = IModuleLayerManager.Layer.BOOT;
        ModuleInjector.inject(layer, jar);
        // ModuleInjector links modules within BOOT. Our caller lives in SERVICE.
        var module = LauncherAccessor.getModuleLayer(layer).findModule("lazyyyyy.faster.mixin").orElseThrow();
        ModLauncherBoot.class.getModule().addReads(module);
    }
}
