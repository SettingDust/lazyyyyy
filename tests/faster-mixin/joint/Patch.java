import java.nio.file.Files;
import java.nio.file.Path;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.mixinstranslator.MixinsTranslator;
import net.lenni0451.classtransform.utils.FailStrategy;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;

/** Put each transformed class in its own classpath root for the independent controls. */
public class Patch {
    public static void main(String[] args) throws Exception {
        var provider = new BasicClassProvider(Patch.class.getClassLoader());
        var manager = new TransformerManager(provider);
        manager.setFailStrategy(FailStrategy.THROW);
        manager.addTransformerPreprocessor(new MixinsTranslator());
        manager.addTransformer(args[1]);
        manager.addTransformer(args[2]);
        patch(manager, provider, Path.of(args[0], "low"), "org.spongepowered.asm.mixin.FabricUtil");
        patch(manager, provider, Path.of(args[0], "ctor"),
                "org.spongepowered.asm.mixin.injection.callback.CallbackInjector");
    }

    private static void patch(TransformerManager manager, BasicClassProvider provider, Path root, String name)
            throws Exception {
        var file = root.resolve(name.replace('.', '/') + ".class");
        Files.createDirectories(file.getParent());
        Files.write(file, manager.transform(name, provider.getClass(name)));
    }
}
