package settingdust.lazyyyyy.bootstrap.faster_mixin.util;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.IClassBytecodeProvider;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public final class ClassNodeReader {
    private ClassNodeReader() {}

    // A wrapper can expose the overload even when invokeinterface resolves against Mixin 0.8.5.
    private static final boolean INTERFACE_SUPPORTS_FLAGS = findFlaggedRead(IClassBytecodeProvider.class) != null;

    private static Method findFlaggedRead(Class<?> type) {
        try {
            return type.getMethod("getClassNode", String.class, boolean.class, int.class);
        } catch (NoSuchMethodException missing) {
            return null;
        }
    }

    // Old ModLauncher providers may implement only the pre-0.8.7 interface.
    private static final ClassValue<Boolean> SUPPORTS_FLAGS = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            var method = findFlaggedRead(type);
            return method != null && !Modifier.isAbstract(method.getModifiers());
        }
    };

    public static ClassNode read(IClassBytecodeProvider provider, String name, boolean runTransformers,
                                 int readerFlags) throws IOException, ClassNotFoundException {
        if (INTERFACE_SUPPORTS_FLAGS && SUPPORTS_FLAGS.get(provider.getClass())) {
            return provider.getClassNode(name, runTransformers, readerFlags);
        }
        return provider.getClassNode(name, runTransformers);
    }
}
