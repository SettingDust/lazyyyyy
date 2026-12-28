package settingdust.lazyyyyy.forge.minecraft.mixin.lazy_entity_renderers.block_entities.compat.structurize;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import settingdust.lazyyyyy.minecraft.RequiresMod;

import java.util.Map;

@RequiresMod("structurize")
@Mixin(BlockEntityRenderDispatcher.class)
public interface BlockEntityRenderDispatcherAccessor {
    @Accessor("renderers")
    Map<BlockEntityType<?>, BlockEntityRenderer<?>> lazyyyyy$blockEntityRenderers();
}
