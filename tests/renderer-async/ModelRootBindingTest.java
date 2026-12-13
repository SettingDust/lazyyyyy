import java.util.concurrent.*;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import settingdust.lazyyyyy.minecraft.entity_model_features.ModelRootBinding;
import settingdust.lazyyyyy.minecraft.entity_model_features.RootBindingPatch;

// Pass legacy EMF 3.3.16 jars. No Minecraft initialization required.
public class ModelRootBindingTest {
    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }

    private static void verify(JarFile jar, String name, int reads, int writes) throws Exception {
        var node = new ClassNode();
        try (var input = jar.getInputStream(jar.getJarEntry("traben/entity_model_features/" + name + ".class"))) {
            new ClassReader(input).accept(node, 0);
        }
        RootBindingPatch.INSTANCE.applyTo(node);
        for (var method : node.methods) {
            for (var insn : method.instructions) {
                if (insn instanceof FieldInsnNode field) check(!field.name.equals("lastCreatedRootModelPart"));
                if (insn instanceof MethodInsnNode call && call.owner.endsWith("/ModelRootBinding")) {
                    if (call.name.equals("set") && call.desc.equals("(Ljava/lang/Object;)V")) writes--;
                    if (call.name.equals("get") && call.desc.equals("()Ljava/lang/Object;")) {
                        check(call.getNext() instanceof TypeInsnNode cast && cast.desc.endsWith("/EMFModelPartRoot"));
                        reads--;
                    }
                }
            }
        }
        check(reads == 0 && writes == 0);
    }

    public static void main(String[] args) throws Exception {
        for (String path : args) {
            try (var jar = new JarFile(path)) {
                verify(jar, "models/EMFModelHandler", 0, 2);
                verify(jar, "mixin/mixins/MixinModel", 1, 1);
            }
        }
        var worker = Executors.newSingleThreadExecutor();
        try {
            for (int i = 0; i < 1000; i++) {
                Object a = new Object(), b = new Object();
                ModelRootBinding.set(a);
                worker.submit(() -> {
                    check(ModelRootBinding.get() == null);
                    ModelRootBinding.set(b);
                }).get(5, TimeUnit.SECONDS);
                check(ModelRootBinding.get() == a);
                ModelRootBinding.set(null);
                worker.submit(() -> {
                    check(ModelRootBinding.get() == b);
                    ModelRootBinding.set(null);
                }).get(5, TimeUnit.SECONDS);
                check(ModelRootBinding.get() == null);
            }
        } finally {
            worker.shutdownNow();
        }
        System.out.println("PASS 1000 interleavings, legacy EMF jars: " + args.length);
    }
}
