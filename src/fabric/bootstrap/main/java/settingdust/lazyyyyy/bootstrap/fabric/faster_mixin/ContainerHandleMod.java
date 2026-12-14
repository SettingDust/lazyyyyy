package settingdust.lazyyyyy.bootstrap.fabric.faster_mixin;

import net.fabricmc.loader.api.ModContainer;
import settingdust.lazyyyyy.bootstrap.faster_mixin.ContainerHandlePath;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class ContainerHandleMod extends ContainerHandlePath {
    private final ModContainer mod;

    public ContainerHandleMod(ModContainer mod) {
        super(mod.getMetadata().getId(), mod.getRootPath());
        this.mod = mod;
    }

    @Override
    public InputStream lazyyyyy$getResourceAsStream(String resource) throws IOException {
        var path = mod.findPath(resource);
        if (path.isPresent()) {
            return Files.newInputStream(path.get());
        } else {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("ContainerHandleMod(%s)", this.getId());
    }
}
