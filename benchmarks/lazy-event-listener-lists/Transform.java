import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.jar.JarFile;
import org.embeddedt.blacksmith.impl.transformers.ListenerListLazyAllocTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

// Patch the original bytes once, before starting the measurement JVMs.
public final class Transform {
    public static void main(String[] args) throws Exception {
        String entry = "net/minecraftforge/eventbus/ListenerList.class";
        byte[] original;
        try (var jar = new JarFile(args[0])) {
            original = jar.getInputStream(jar.getJarEntry(entry)).readAllBytes();
        }
        for (int i = 1; i < args.length; ++i) {
            String mode = args[i];
            byte[] result;
            if (mode.equals("blacksmith")) {
                var patch = new ListenerListLazyAllocTransformer();
                var node = new ClassNode();
                new ClassReader(original).accept(node, 0);
                var writer = new ClassWriter(patch.getWriteFlags());
                patch.replaceClass(node).accept(writer);
                result = writer.toByteArray();
            } else {
                var node = new ClassNode();
                new ClassReader(original).accept(node, 0);
                // Measure only the feature implementation. Packaged.java exercises discovery and configuration.
                var install = Class.forName("settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists.ListenerListGate")
                        .getDeclaredMethod("install", ClassNode.class, ClassLoader.class);
                install.setAccessible(true);
                install.invoke(null, node, Transform.class.getClassLoader());
                var writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                node.accept(writer);
                result = writer.toByteArray();
            }
            if (result == null || Arrays.equals(original, result)) throw new AssertionError("Not patched: " + mode);
            var target = Path.of(mode, entry);
            Files.createDirectories(target.getParent());
            Files.write(target, result);
        }
    }
}
