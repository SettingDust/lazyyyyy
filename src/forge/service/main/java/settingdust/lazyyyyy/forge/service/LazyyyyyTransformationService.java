package settingdust.lazyyyyy.forge.service;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import net.lenni0451.reflect.stream.RStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.launch.MixinLaunchPlugin;
import settingdust.lazyyyyy.bootstrap.Lazyyyyy;
import settingdust.preloading_tricks.modlauncher.module_injector.ModuleReplacer;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LazyyyyyTransformationService implements ITransformationService {
    private static final Logger LOGGER = LogManager.getLogger("Lazyyyyy");

    // The PT entrypoint runs during service discovery, before ModLauncher calls onLoad.
    static Path mixinReplacement;
    private boolean replaceAfterLoad;

    @NotNull
    @Override
    public String name() {
        return Lazyyyyy.ID;
    }

    @Override
    public void initialize(IEnvironment environment) {
    }

    @Override
    public void onLoad(IEnvironment environment, Set<String> otherServices) {
        if (mixinReplacement == null) return;

        // Connector replaces Mixin during construction. MixinBooster can still replace it
        // in onLoad, whose service order is unspecified. Wait for the next phase in that case.
        replaceAfterLoad = otherServices.stream().anyMatch(name -> name.startsWith("mixin-booster-"));
        if (!replaceAfterLoad) replaceMixin();
    }

    @Override
    public void argumentValues(OptionResult option) {
        // ModLauncher 10 dispatches this after all onLoad calls and before initialize.
        if (replaceAfterLoad) {
            replaceAfterLoad = false;
            replaceMixin();
        }
    }

    private void replaceMixin() {
        LOGGER.info("Replacing mixin in BOOT layer");
        ModuleReplacer.replace("org.spongepowered.mixin", mixinReplacement, IModuleLayerManager.Layer.BOOT);

        LOGGER.info("Replacing mixin service launch plugin");
        var launchPluginHandler = RStream.of(Launcher.class)
                .fields()
                .by("launchPlugins")
                .get(Launcher.INSTANCE);
        Map<String, ILaunchPluginService> plugins = RStream.of(LaunchPluginHandler.class)
                .fields()
                .by("plugins")
                .get(launchPluginHandler);
        plugins.put("mixin", new MixinLaunchPlugin());
    }

    @Override
    public @NotNull List<ITransformer> transformers() {
        return List.of();
    }
}
