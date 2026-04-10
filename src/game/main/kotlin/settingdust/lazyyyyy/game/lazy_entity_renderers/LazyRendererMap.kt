package settingdust.lazyyyyy.game.lazy_entity_renderers

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.entity.BlockEntityType

class LazyEntityRendererMap(initial: Map<EntityType<*>, EntityRenderer<*>>) :
    AbstractMutableMap<EntityType<*>, EntityRenderer<*>>() {

    private val cache = LinkedHashMap<EntityType<*>, EntityRenderer<*>>(initial)

    override val entries: MutableSet<MutableMap.MutableEntry<EntityType<*>, EntityRenderer<*>>>
        get() = cache.entries

    override fun put(key: EntityType<*>, value: EntityRenderer<*>): EntityRenderer<*>? =
        cache.put(key, value)

    @Suppress("UNCHECKED_CAST")
    override fun get(key: EntityType<*>): EntityRenderer<*>? {
        val current = cache[key] ?: return null
        if (current is OnDemandEntityRenderer<*>) {
            val resolved = (current as OnDemandEntityRenderer<Nothing>).resolveNow()
            cache[key] = resolved
            return resolved
        }
        return current
    }
}

@Suppress("UNCHECKED_CAST")
class LazyPlayerRendererMap private constructor(
    private val cache: LinkedHashMap<Any, EntityRenderer<*>>
) : AbstractMutableMap<Any, EntityRenderer<out Player>>() {

    constructor(initial: Map<Any, EntityRenderer<out Player>>) :
        this(LinkedHashMap(initial as Map<Any, EntityRenderer<*>>))

    override val entries: MutableSet<MutableMap.MutableEntry<Any, EntityRenderer<out Player>>>
        get() = cache.entries as MutableSet<MutableMap.MutableEntry<Any, EntityRenderer<out Player>>>

    override fun put(key: Any, value: EntityRenderer<out Player>): EntityRenderer<out Player>? =
        cache.put(key, value) as? EntityRenderer<out Player>

    override fun get(key: Any): EntityRenderer<out Player>? {
        val current = cache[key] ?: return null
        if (current is OnDemandPlayerRenderer) {
            val resolved = current.resolveNow()
            cache[key] = resolved
            return resolved as EntityRenderer<out Player>
        }
        return current as EntityRenderer<out Player>
    }
}

class LazyBlockEntityRendererMap(initial: Map<BlockEntityType<*>, BlockEntityRenderer<*>>) :
    AbstractMutableMap<BlockEntityType<*>, BlockEntityRenderer<*>>() {

    private val cache = LinkedHashMap<BlockEntityType<*>, BlockEntityRenderer<*>>(initial)

    override val entries: MutableSet<MutableMap.MutableEntry<BlockEntityType<*>, BlockEntityRenderer<*>>>
        get() = cache.entries

    override fun put(key: BlockEntityType<*>, value: BlockEntityRenderer<*>): BlockEntityRenderer<*>? =
        cache.put(key, value)

    @Suppress("UNCHECKED_CAST")
    override fun get(key: BlockEntityType<*>): BlockEntityRenderer<*>? {
        val current = cache[key] ?: return null
        if (current is OnDemandBlockEntityRenderer<*>) {
            val resolved = (current as OnDemandBlockEntityRenderer<Nothing>).resolveNow()
            cache[key] = resolved
            return resolved
        }
        return current
    }
}
