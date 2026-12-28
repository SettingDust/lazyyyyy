package settingdust.lazyyyyy.neoforge.render;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class TracerCandidates {
    private TracerCandidates() {}

    // Cache keys only. Entity type membership can change on a data pack reload.
    private static final TagKey<EntityType<?>> RED = tag("redtracersmall");
    private static final TagKey<EntityType<?>> GREEN = tag("greentracersmall");
    private static final TagKey<EntityType<?>> YELLOW = tag("yellowtracersmall");
    private static final TagKey<EntityType<?>> SPARK = tag("sparktracer");
    private static final TagKey<EntityType<?>> SHELL = tag("artillery");
    private static final TagKey<EntityType<?>> BULLET = tag("bullet");

    private static TagKey<EntityType<?>> tag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("wariumce", name));
    }

    public static boolean matches(Entity entity) {
        EntityType<?> type = entity.getType();
        // Non-tracer shells and bullets still need their splash effects.
        return type.is(RED) || type.is(GREEN) || type.is(YELLOW) || type.is(SPARK)
            || type.is(SHELL) || type.is(BULLET);
    }
}
