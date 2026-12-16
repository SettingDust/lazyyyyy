package settingdust.lazyyyyy.minecraft.v20_1.lazy_entity_renderers

import net.minecraft.client.renderer.entity.EntityRendererProvider
import java.util.function.Consumer

object BotaniaArmorModels {
    @Volatile private var pending: EntityRendererProvider.Context? = null

    @Synchronized
    fun reload(context: EntityRendererProvider.Context) {
        pending = context
    }

    fun ensureLoaded(init: Consumer<EntityRendererProvider.Context>) {
        if (pending == null) return
        synchronized(this) {
            val context = pending ?: return
            init.accept(context)
            pending = null
        }
    }
}
