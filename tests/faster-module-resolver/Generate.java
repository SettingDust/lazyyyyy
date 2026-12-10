import java.nio.file.*;
import java.util.*;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.utils.tree.BasicClassProvider;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

public class Generate {
    // Inspect the propagation slice of makeGraph, not merely the class digest.
    static List<String> calls(byte[] code) {
        var node = new ClassNode();
        new ClassReader(code).accept(node, 0);
        var method = node.methods.stream().filter(m -> m.name.equals("makeGraph")
                && m.desc.equals("(Ljava/lang/module/Configuration;)Ljava/util/Map;"))
                .findFirst().orElseThrow();
        var result = new ArrayList<String>();
        boolean active = false;
        for (var insn : method.instructions) {
            if (!(insn instanceof MethodInsnNode m)) continue;
            String call = m.owner + "." + m.name + m.desc;
            active |= call.equals("java/util/ArrayList.<init>()V");
            if (active) result.add(call);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        var manager = new TransformerManager(new BasicClassProvider());
        manager.addTransformer("settingdust.lazyyyyy.faster_module_resolver.transformer.ResolverTransformer");
        byte[] original;
        try (var stream = Object.class.getResourceAsStream("/java/lang/module/Resolver.class")) {
            original = stream.readAllBytes();
        }
        var changed = manager.transform("java.lang.module.Resolver", original);
        var before = calls(original);
        var after = calls(Objects.requireNonNull(changed, "transform not applied"));
        String values = "java/util/Map.values()Ljava/util/Collection;";
        String entrySet = "java/util/Map.entrySet()Ljava/util/Set;";
        String automatic = "java/lang/module/ModuleDescriptor.isAutomatic()Z";
        if (Collections.frequency(before, values) != 1 || after.contains(values)
                || Collections.frequency(after, entrySet) != Collections.frequency(before, entrySet) + 1
                || Collections.frequency(after, automatic) != Collections.frequency(before, automatic) + 1)
            throw new AssertionError("propagation slice mismatch: before=" + before + ", after=" + after);
        Path target = Path.of(args[0], "java/lang/module/Resolver.class");
        Files.createDirectories(target.getParent());
        Files.write(target, changed);
    }
}
