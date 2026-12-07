package settingdust.lazyyyyy.minecraft.v21_1.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import settingdust.lazyyyyy.minecraft.util.PackResourceOutputAdapter;
import settingdust.lazyyyyy.util.CommonIdentifier;

import java.io.InputStream;
import java.util.Objects;

public final class ResourceLocationPackResourceOutputAdapter implements PackResourceOutputAdapter {
    @Override
    public void acceptResource(
        PackResources.ResourceOutput output,
        CommonIdentifier location,
        IoSupplier<InputStream> resource
    ) {
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(resource, "resource");
        output.accept((ResourceLocation) (Object) location, resource);
    }
}
