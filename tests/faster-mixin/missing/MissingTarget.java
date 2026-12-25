import java.nio.file.Files;
import java.nio.file.Path;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mixinstranslator.MixinsTranslator;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

public class MissingTarget {
    public static void main(String[] args) throws Exception {
        if (args.length == 1) {
            // Run in a separate JVM so the original FabricUtil is never cached by the probe.
            var provider = new BasicClassProvider(MissingTarget.class.getClassLoader());
            var manager = new TransformerManager(provider);
            manager.setFailStrategy(FailStrategy.THROW);
            manager.addTransformerPreprocessor(new MixinsTranslator());
            manager.addTransformer(args[0]);
            var name = "org.spongepowered.asm.mixin.FabricUtil";
            var file = Path.of("org/spongepowered/asm/mixin/FabricUtil.class");
            Files.createDirectories(file.getParent());
            Files.write(file, manager.transform(name, provider.getClass(name)));
            return;
        }

        MixinBootstrap.init();
        var phase = MixinEnvironment.class.getDeclaredMethod("gotoPhase", MixinEnvironment.Phase.class);
        phase.setAccessible(true);
        phase.invoke(null, MixinEnvironment.Phase.DEFAULT);
        var ctor = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer").getDeclaredConstructor();
        ctor.setAccessible(true);
        var transformer = (IMixinTransformer) ctor.newInstance();
        Mixins.addConfiguration("missing.json");
        // Any unrelated class triggers PREPARE. No injection or game class is needed.
        try (var input = MissingTarget.class.getResourceAsStream("/OfflineService.class")) {
            transformer.transformClassBytes("OfflineService", "OfflineService", input.readAllBytes());
        }
    }
}
