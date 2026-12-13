package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.BlockEntityType
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*
import settingdust.lazyyyyy.util.MinecraftVersion

class BlockEntityRendererMapFactory20 : BlockEntityRendererMapFactory {
    init { MinecraftVersion.V1_20_1.requireCurrent() }

    @Suppress("UNCHECKED_CAST")
    override fun create(providers: Map<*, *>, context: BlockEntityRendererProvider.Context) = LazyRendererMap.create(
        "block entity", providers as Map<BlockEntityType<*>, BlockProvider>,
        { RendererExclusions.allowsBlockEntity(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(it)) },
        RendererEvents.BLOCK_ENTITY_RENDERER_CREATED, { Lazyyyyy.LOGGER.warn(it) }
    ) { it.create(context) }

    @Suppress("UNCHECKED_CAST")
    override fun notifyCreated(renderers: Map<*, *>) {
        val created = RendererEvents.BLOCK_ENTITY_RENDERER_CREATED.invoker
        (renderers as Map<BlockEntityType<*>, BlockRendererValue>).forEach { [key, renderer] -> created(key, renderer) }
    }
}
