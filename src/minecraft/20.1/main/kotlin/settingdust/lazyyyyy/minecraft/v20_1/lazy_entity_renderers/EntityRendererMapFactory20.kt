package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import settingdust.lazyyyyy.Lazyyyyy
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*
import settingdust.lazyyyyy.util.MinecraftVersion

class EntityRendererMapFactory20 : EntityRendererMapFactory {
    init { MinecraftVersion.V1_20_1.requireCurrent() }

    @Suppress("UNCHECKED_CAST")
    override fun create(providers: Map<*, *>, context: EntityRendererProvider.Context) = LazyRendererMap.create(
        "entity", providers as Map<EntityType<*>, EntityRendererProvider<*>>,
        { RendererExclusions.allowsEntity(BuiltInRegistries.ENTITY_TYPE.getKey(it)) },
        RendererEvents.ENTITY_RENDERER_CREATED, { Lazyyyyy.LOGGER.warn(it) }
    ) { it.create(context) }

    @Suppress("UNCHECKED_CAST")
    override fun notifyCreated(renderers: Map<*, *>) {
        val created = RendererEvents.ENTITY_RENDERER_CREATED.invoker
        (renderers as Map<EntityType<*>, EntityRendererValue>).forEach { [key, renderer] -> created(key, renderer) }
    }
}
