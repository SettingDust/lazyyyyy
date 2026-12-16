package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.*
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter

class EntityRendererMapFactory20 : EntityRendererMapFactory {
    init { MinecraftVersion.V1_20_1.requireCurrent() }

    @Suppress("UNCHECKED_CAST")
    override fun create(providers: Map<*, *>, context: EntityRendererProvider.Context): Map<*, *> {
        if (LoaderAdapter.getInstance().isModLoaded("botania")) BotaniaArmorModels.reload(context)
        return RendererTableFactory.entities(
            providers as Map<EntityType<*>, EntityRendererProvider<*>>, context,
            RendererEvents.ENTITY_RENDERER_CREATED, { BuiltInRegistries.ENTITY_TYPE.getKey(it) }
        ) { it.create(context) }
    }

    override fun notifyCreated(renderers: Map<*, *>) =
        RendererTableFactory.notifyCreated(renderers, RendererEvents.ENTITY_RENDERER_CREATED)
}

interface AsyncRendererProvider : RendererTaskOverride<EntityRendererValue> {
    override fun prepareRenderer(context: EntityRendererProvider.Context): (() -> EntityRendererValue)?
}
