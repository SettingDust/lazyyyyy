package settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.world.entity.EntityType
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererQueue
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererTableFactory
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererTaskOverride

interface AsyncRendererProvider : RendererTaskOverride<EntityRendererValue> {
    override fun prepareRenderer(context: EntityRendererProvider.Context): (() -> EntityRendererValue)?
}

object AsyncRenderers {
    @JvmStatic
    fun prepare(provider: EntityRendererProvider<*>, context: EntityRendererProvider.Context): (() -> EntityRendererValue)? =
        RendererTableFactory.prepare(true, provider, context) { provider.create(context) }

    @JvmStatic
    fun ready(table: Map<*, *>, key: EntityType<*>) = RendererQueue.ready(table, key)
}
