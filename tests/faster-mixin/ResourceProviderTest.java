import java.io.*;
import java.nio.file.NoSuchFileException;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigSource;
import org.spongepowered.asm.service.IMixinService;
import settingdust.lazyyyyy.bootstrap.faster_mixin.resource_provider.IResourceProvider;

public class ResourceProviderTest {
    interface Source extends IMixinConfigSource, IResourceProvider {}
    static final InputStream LOCAL = InputStream.nullInputStream();
    static final InputStream GLOBAL = InputStream.nullInputStream();
    static int calls;
    static final IMixinService SERVICE = name -> {
        if (!name.equals("resource")) throw new AssertionError(name);
        calls++;
        return GLOBAL;
    };

    static void check(InputStream actual, InputStream expected) {
        if (actual != expected || calls != (expected == GLOBAL ? 1 : 0))
            throw new AssertionError("Expected " + expected + ", got " + actual + ", calls=" + calls);
        calls = 0;
    }

    static void verify(Source source, InputStream config, InputStream restricted) {
        check(IResourceProvider.getResourceAsStream("resource", source, SERVICE), config);
        check(IResourceProvider.getRefmapAsStream("resource", source, SERVICE, false), restricted);
        check(IResourceProvider.getRefmapAsStream("resource", source, SERVICE, true), config);
    }

    public static void main(String[] args) {
        verify(null, GLOBAL, GLOBAL);
        verify(name -> LOCAL, LOCAL, LOCAL);
        verify(name -> null, GLOBAL, null);
        verify(name -> { throw new NoSuchFileException(name); }, GLOBAL, null);
        verify(name -> { throw new FileNotFoundException(name); }, GLOBAL, null);
        verify(name -> { throw new IOException(name); }, GLOBAL, GLOBAL);
    }
}
