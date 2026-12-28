import java.nio.file.*;
import java.util.*;
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil;

@SuppressWarnings("removal")
public class ServiceLoaderTest {
    public interface Service {}
    public static class Good implements Service {}
    public static class Broken implements Service {
        public Broken() { throw failure; }
    }
    static RuntimeException failure;

    static void expectFatal(Error expected, Runnable action) {
        try {
            action.run();
        } catch (Error actual) {
            if (actual == expected) return;
            throw actual;
        }
        throw new AssertionError("Swallowed " + expected);
    }

    public static void main(String[] args) throws Exception {
        Path descriptor = Path.of("META-INF/services", Service.class.getName());
        Files.writeString(descriptor, Broken.class.getName() + "\n" + Good.class.getName());
        for (Error fatal : List.of(new InternalError(), new ThreadDeath())) {
            failure = new IllegalStateException(fatal);
            expectFatal(fatal, () -> ServiceLoaderUtil.findServices(Service.class, false));
            ClassLoader loader = new ClassLoader() {
                @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
                    if (name.equals(Broken.class.getName())) throw fatal;
                    return super.loadClass(name);
                }
            };
            expectFatal(fatal, () -> ServiceLoaderUtil.findServices(Service.class,
                    ServiceLoader.load(Service.class, loader), ServiceLoaderUtil.DEFAULT_LOGGER, true));
        }
        failure = new RuntimeException();
        failure.initCause(new RuntimeException(failure));
        if (!(ServiceLoaderUtil.findService(Service.class) instanceof Good)) throw new AssertionError();
        Files.writeString(descriptor, "missing.Provider\n" + Broken.class.getName());
        if (!ServiceLoaderUtil.findServices(Service.class, false).isEmpty()) throw new AssertionError();
        try {
            ServiceLoaderUtil.findService(Service.class);
            throw new AssertionError("Missing required service");
        } catch (IllegalStateException expected) {
            if (expected.getSuppressed().length != 2) throw expected;
        }
    }
}
