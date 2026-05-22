package settingdust.lazyyyyy.mixin.minecraft.v20.lazy_entity_renderers;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyEntityRendererMap;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyPlayerRendererMap;

import java.util.Map;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Shadow
    private Map<EntityType<?>, EntityRenderer<?>> renderers;
    @Shadow
    private Map<Object, EntityRenderer<? extends Player>> playerRenderers;

    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void lazyyyyy$wrapRendererMaps(final ResourceManager resourceManager, final CallbackInfo ci) {
        renderers = new LazyEntityRendererMap(renderers);
        playerRenderers = new LazyPlayerRendererMap(playerRenderers);
    }
}
