package settingdust.lazyyyyy.bootstrap.faster_mixin.resource_provider;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigSource;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.NoSuchFileException;

public interface IResourceProvider {
    ILogger LOGGER = MixinService.getService().getLogger("Lazyyyyy");

    static @Nullable InputStream getResourceAsStream(
            String resource,
            @Nullable IMixinConfigSource source,
            IMixinService service) {
        if (source instanceof IResourceProvider provider) {
            try {
                InputStream stream = provider.lazyyyyy$getResourceAsStream(resource);
                if (stream != null) return stream;
            } catch (IOException e) {
                LOGGER.warn("Resource {} not found in source {}. Fallback to slower method", resource, source);
            }
        } else {
            LOGGER.debug("Resource {} source {} is not IResourceProvider", resource, source);
        }
        return service.getResourceAsStream(resource);
    }

    static @Nullable InputStream getRefmapAsStream(
            String resource, @Nullable IMixinConfigSource source, IMixinService service, boolean globalSearch) {
        if (!(source instanceof IResourceProvider provider)) {
            return service.getResourceAsStream(resource);
        }

        try {
            InputStream stream = provider.lazyyyyy$getResourceAsStream(resource);
            if (stream != null) return stream;
        } catch (NoSuchFileException | FileNotFoundException missing) {
            // Path-based providers report a miss by exception; Fabric returns null.
        } catch (IOException failure) {
            LOGGER.warn("Cannot read refmap {} from source {}; using Mixin service: {}", resource, source, failure.toString());
            return service.getResourceAsStream(resource);
        }
        return globalSearch ? service.getResourceAsStream(resource) : null;
    }

    @Nullable InputStream lazyyyyy$getResourceAsStream(String resource) throws IOException;
}
