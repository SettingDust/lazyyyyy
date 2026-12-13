package settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers;

import java.util.Map;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.renderer.entity.EntityRenderers;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers.PlayerTable;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererFeatureConfig;

@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {
    @Shadow @Final private static Map<PlayerSkin.Model, EntityRendererProvider<AbstractClientPlayer>> PLAYER_PROVIDERS;

    @WrapMethod(method = "createPlayerRenderers", require = 1)
    private static Map<?, ?> lazyyyyy$players(
            EntityRendererProvider.Context context, Operation<Map<?, ?>> original) {
        if (LazyRendererFeatureConfig.INSTANCE.getPlayers()) {
            return PlayerTable.create(PLAYER_PROVIDERS, context);
        }
        Map<?, ?> renderers = original.call(context);
        PlayerTable.notifyCreated(renderers);
        return renderers;
    }
}
