package settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.OnDemandBlockEntityRenderer;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererCompatPolicy;

@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {

    @Dynamic
    @WrapOperation(
            method = "lambda$createEntityRenderers$0",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    remap = true,
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRendererProvider;create(Lnet/minecraft/client/renderer/blockentity/BlockEntityRendererProvider$Context;)Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;"
            )
    )
    private static <T extends BlockEntity> BlockEntityRenderer<T> lazyyyyy$wrapBlockEntityRenderer(
            final BlockEntityRendererProvider<T> instance,
            final BlockEntityRendererProvider.Context context,
            final Operation<BlockEntityRenderer<T>> original,
            @Local(argsOnly = true) final BlockEntityType<T> type
    ) {
        if (!RendererCompatPolicy.INSTANCE.shouldUseLazyForBlockEntityType(type)) {
            return original.call(instance, context);
        }
        return new OnDemandBlockEntityRenderer<>(() -> original.call(instance, context));
    }
}
