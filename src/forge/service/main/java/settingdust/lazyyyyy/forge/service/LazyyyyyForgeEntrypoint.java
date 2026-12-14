package settingdust.lazyyyyy.forge.service;

import cpw.mods.modlauncher.api.IModuleLayerManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import settingdust.lazyyyyy.bootstrap.Lazyyyyy;
import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;
import settingdust.lazyyyyy.bootstrap.faster_mixin.FasterMixinEntrypoint;
import settingdust.lazyyyyy.bootstrap.util.UcpClassLoaderInjector;
import settingdust.preloading_tricks.api.PreloadingEntrypoint;
import settingdust.preloading_tricks.api.modlauncher.ModLauncherPreloadingCallbacks;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleAccessor;
import settingdust.preloading_tricks.forgelike.module_injector.accessor.ModuleLayerAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleConfigurationCreator;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleInjector;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.LauncherAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleClassLoaderAccessor;
import settingdust.preloading_tricks.modlauncher.module_injector.accessor.ModuleLayerHandlerAccessor;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LazyyyyyForgeEntrypoint implements PreloadingEntrypoint {
    private static final Logger LOGGER = LogManager.getLogger("Lazyyyyy");

    private final Path rootPath;

    public LazyyyyyForgeEntrypoint() {
        // Load configuration
        LazyyyyyEarlyConfig.instance().load();

        try {
            var codeSource = getClass().getProtectionDomain().getCodeSource();
            rootPath = Path.of(codeSource.getLocation().toURI());
            injectBoot();
            FasterMixinEntrypoint.init(getClass().getClassLoader(), LOGGER::info);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        ClassTransformBootstrap.INSTANCE.addConfig("lazyyyyy.forge.classtransform.json", getClass().getClassLoader());

        ModLauncherPreloadingCallbacks.COLLECT_ADDITIONAL_DEPENDENCY_SOURCES.register(manager -> {
            manager.add(rootPath, Lazyyyyy.ID + "_service");
        });

        UcpClassLoaderInjector.removeFromClassLoader(
                ClassLoader.getSystemClassLoader(),
                it -> it.getFile().equals("mixin-0.8.5.jar"));
    }

    private void injectBoot() {
        try {
            var bootClassLoader = ModuleLayerHandlerAccessor.getModuleClassLoader(IModuleLayerManager.Layer.BOOT);
            var bootJars = Files.list(rootPath.resolve("boot"))
                    .filter(it -> it.getFileName().toString().endsWith(".jar"))
                    .toList();
            var configuration = ModuleConfigurationCreator.createConfigurationFromPaths(
                    bootJars,
                    ModuleClassLoaderAccessor.getConfiguration(bootClassLoader)
            );
            var bootLayer = LauncherAccessor.getModuleLayer(IModuleLayerManager.Layer.BOOT);
            ModuleInjector.inject(
                    configuration,
                    bootClassLoader,
                    bootLayer
            );

            LOGGER.info("Injected {} jars into BOOT layer", bootJars.size());
            LOGGER.debug("Injected jars: {}", bootJars);

            var bootNameToModule = ModuleLayerAccessor.getNameToModule(bootLayer);
            var serviceModules = LauncherAccessor.getModuleLayer(IModuleLayerManager.Layer.SERVICE).modules();
            for (final var module : configuration.modules()) {
                for (final var serviceModule : serviceModules) {
                    ModuleAccessor.implAddReads(serviceModule, bootNameToModule.get(module.name()));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
