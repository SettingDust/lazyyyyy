package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

class BlockEntityRendererMapFactory20 : BlockEntityRendererMapFactory {
    init { MinecraftVersion.V1_20_1.requireCurrent() }

    @Suppress("UNCHECKED_CAST")
    override fun create(providers: Map<*, *>, context: BlockEntityRendererProvider.Context) =
        RendererTableFactory.blockEntities(
            providers as Map<BlockEntityType<*>, BlockProvider>,
            RendererEvents.BLOCK_ENTITY_RENDERER_CREATED, { BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(it) }
        ) { it.create(context) }

    override fun notifyCreated(renderers: Map<*, *>) =
        RendererTableFactory.notifyCreated(renderers, RendererEvents.BLOCK_ENTITY_RENDERER_CREATED)
}
