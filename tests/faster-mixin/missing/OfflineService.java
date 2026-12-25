import org.spongepowered.asm.service.*;
import org.spongepowered.asm.launch.platform.container.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.io.*;

/** Classpath-only Mixin host. No launcher or game required. */
public final class OfflineService extends MixinServiceAbstract
        implements IClassProvider, IClassBytecodeProvider, IGlobalPropertyService {
    protected org.spongepowered.asm.logging.ILogger createLogger(String name) {
        return new org.spongepowered.asm.logging.LoggerAdapterConsole(name);
    }

    public String getName() { return "Test"; }
    public boolean isValid() { return true; }
    public IClassProvider getClassProvider() { return this; }
    public IClassBytecodeProvider getBytecodeProvider() { return this; }
    public ITransformerProvider getTransformerProvider() { return null; }
    public IClassTracker getClassTracker() { return null; }
    public IMixinAuditTrail getAuditTrail() { return null; }
    public IFeatureValidator getFeatureValidator() { return null; }
    public IAdviceProvider getAdviceProvider() { return null; }
    public Collection<String> getPlatformAgents() { return List.of(); }
    public IContainerHandle getPrimaryContainer() { return new ContainerHandleVirtual("Test"); }
    public InputStream getResourceAsStream(String n) { return OfflineService.class.getClassLoader().getResourceAsStream(n); }
    public java.net.URL[] getClassPath() { return new java.net.URL[0]; }

    public Class<?> findClass(String name) throws ClassNotFoundException {
        return findClass(name, false);
    }

    public Class<?> findAgentClass(String name, boolean init) throws ClassNotFoundException {
        return findClass(name, init);
    }

    public Class<?> findClass(String name, boolean init) throws ClassNotFoundException {
        return Class.forName(name, init, getClass().getClassLoader());
    }

    public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
        return getClassNode(name, true);
    }

    public ClassNode getClassNode(String name, boolean transform) throws ClassNotFoundException, IOException {
        return getClassNode(name, transform, 0);
    }

    public ClassNode getClassNode(String name, boolean transform, int flags) throws ClassNotFoundException, IOException {
        try (var stream = getResourceAsStream(name.replace('.', '/') + ".class")) {
            if (stream == null) throw new ClassNotFoundException(name);
            var node = new ClassNode();
            new ClassReader(stream).accept(node, flags);
            return node;
        }
    }

    private record Key(String name) implements IPropertyKey {}
    private final Map<IPropertyKey, Object> properties = new HashMap<>();

    public IPropertyKey resolveKey(String name) { return new Key(name); }
    public void setProperty(IPropertyKey key, Object value) { properties.put(key, value); }
    public <T> T getProperty(IPropertyKey key) { return getProperty(key, null); }

    @SuppressWarnings("unchecked")
    public <T> T getProperty(IPropertyKey key, T fallback) {
        return (T) properties.getOrDefault(key, fallback);
    }

    public String getPropertyString(IPropertyKey key, String fallback) {
        return String.valueOf(properties.getOrDefault(key, fallback));
    }
}
