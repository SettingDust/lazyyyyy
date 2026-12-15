package settingdust.lazyyyyy.mixin.minecraft.v26.lazy_entity_renderers.async;

import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityRenderDispatcher.class)
public interface DispatcherAccessor {
    @Accessor("renderers") Map<EntityType<?>, EntityRenderer<?, ?>> lazyyyyy$renderers();
}
