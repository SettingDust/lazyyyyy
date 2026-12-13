package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import settingdust.lazyyyyy.util.ServiceLoaderUtil

interface EntityRendererMapFactory {
    companion object : EntityRendererMapFactory by ServiceLoaderUtil.findService(EntityRendererMapFactory::class.java)

    fun create(providers: Map<*, *>, context: EntityRendererProvider.Context): Map<*, *>
    fun notifyCreated(renderers: Map<*, *>)
}
