package settingdust.lazyyyyy.forgelike.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Function;

public final class WariumTracers implements Predicate<Entity> {
    private final TagKey<EntityType<?>> red, green, yellow, spark, shell, bullet;

    // Cache keys only. Data packs can change membership on reload.
    public WariumTracers(Function<String, ResourceLocation> id) {
        red = TagKey.create(Registries.ENTITY_TYPE, id.apply("redtracersmall"));
        green = TagKey.create(Registries.ENTITY_TYPE, id.apply("greentracersmall"));
        yellow = TagKey.create(Registries.ENTITY_TYPE, id.apply("yellowtracersmall"));
        spark = TagKey.create(Registries.ENTITY_TYPE, id.apply("sparktracer"));
        shell = TagKey.create(Registries.ENTITY_TYPE, id.apply("artillery"));
        bullet = TagKey.create(Registries.ENTITY_TYPE, id.apply("bullet"));
    }

    @Override
    public boolean apply(Entity entity) {
        EntityType<?> type = entity.getType();
        // Shells and bullets without tracers still need their splash effects.
        return type.is(red) || type.is(green) || type.is(yellow) || type.is(spark)
            || type.is(shell) || type.is(bullet);
    }
}
