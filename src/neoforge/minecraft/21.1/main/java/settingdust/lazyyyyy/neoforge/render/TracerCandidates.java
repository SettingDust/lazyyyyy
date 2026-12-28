package settingdust.lazyyyyy.neoforge.render;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import settingdust.lazyyyyy.forgelike.minecraft.WariumTracers;

public final class TracerCandidates {
    private TracerCandidates() {}

    private static final WariumTracers CANDIDATES =
        new WariumTracers(name -> ResourceLocation.fromNamespaceAndPath("wariumce", name));

    public static boolean matches(Entity entity) {
        return CANDIDATES.apply(entity);
    }
}
