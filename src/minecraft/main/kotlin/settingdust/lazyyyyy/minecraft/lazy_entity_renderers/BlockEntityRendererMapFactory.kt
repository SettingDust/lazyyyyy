package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil

interface BlockEntityRendererMapFactory {
    companion object : BlockEntityRendererMapFactory by ServiceLoaderUtil.findService(BlockEntityRendererMapFactory::class.java)

    fun create(providers: Map<*, *>, context: BlockEntityRendererProvider.Context): Map<*, *>
    fun notifyCreated(renderers: Map<*, *>)
}
