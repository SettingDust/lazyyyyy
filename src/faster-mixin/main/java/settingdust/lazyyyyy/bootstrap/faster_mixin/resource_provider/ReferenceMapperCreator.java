package settingdust.lazyyyyy.bootstrap.faster_mixin.resource_provider;

import com.google.common.io.Closeables;
import com.google.gson.JsonParseException;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigSource;
import org.spongepowered.asm.mixin.refmap.ReferenceMapper;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.logging.MessageRouter;
import settingdust.lazyyyyy.bootstrap.faster_mixin.util.LazyyyyyEarlyConfigInvoker;

import javax.tools.Diagnostic;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Set;

public final class ReferenceMapperCreator {
    public static ReferenceMapper read(String resourcePath, IMixinConfigSource source, String configName) {
        return read(resourcePath, source, ConfiguredPolicy.INSTANCE.allowsGlobalSearch(configName));
    }

    record SearchPolicy(boolean global, Set<String> allowlist) {
        boolean allowsGlobalSearch(String configName) {
            return global || allowlist.contains(configName);
        }
    }

    private static final class ConfiguredPolicy {
        static final SearchPolicy INSTANCE = new SearchPolicy(
                LazyyyyyEarlyConfigInvoker.isFeatureEnabled("faster_mixin.refmap_global_search"),
                LazyyyyyEarlyConfigInvoker.getRefmapGlobalSearchAllowlist());
    }

    static ReferenceMapper read(String resourcePath, IMixinConfigSource source, boolean globalSearch) {
        Reader reader = null;
        try {
            IMixinService service = MixinService.getService();
            InputStream resource = IResourceProvider.getRefmapAsStream(resourcePath, source, service, globalSearch);
            if (resource != null) {
                reader = new InputStreamReader(resource);
                return ReferenceMapper.read(reader, resourcePath);
            }
        } catch (JsonParseException ex) {
            MessageRouter.getMessager().printMessage(
                    Diagnostic.Kind.ERROR, String.format(
                            "Invalid REFMAP JSON in %s: %s %s",
                            resourcePath, ex.getClass().getName(), ex.getMessage()));
        } catch (Exception ex) {
            MessageRouter.getMessager().printMessage(
                    Diagnostic.Kind.ERROR, String.format(
                            "Failed reading REFMAP JSON from %s: %s %s",
                            resourcePath, ex.getClass().getName(), ex.getMessage()));
        } finally {
            Closeables.closeQuietly(reader);
        }

        return ReferenceMapper.DEFAULT_MAPPER;
    }
}
