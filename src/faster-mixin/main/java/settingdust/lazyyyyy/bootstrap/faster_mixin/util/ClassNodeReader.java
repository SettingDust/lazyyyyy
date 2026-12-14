package settingdust.lazyyyyy.bootstrap.faster_mixin.util;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.IClassBytecodeProvider;

import java.io.IOException;
import java.lang.reflect.Modifier;

public final class ClassNodeReader {
    private ClassNodeReader() {}

    // Old ModLauncher providers may implement only the pre-0.8.7 interface.
    private static final ClassValue<Boolean> SUPPORTS_FLAGS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            try {
                var method = type.getMethod("getClassNode", String.class, boolean.class, int.class);
                return !Modifier.isAbstract(method.getModifiers());
            } catch (NoSuchMethodException missing) {
                return false;
            }
        }
    };

    public static ClassNode read(IClassBytecodeProvider provider, String name, boolean runTransformers,
                                 int readerFlags) throws IOException, ClassNotFoundException {
        if (SUPPORTS_FLAGS.get(provider.getClass())) {
            return provider.getClassNode(name, runTransformers, readerFlags);
        }
        return provider.getClassNode(name, runTransformers);
    }
}
