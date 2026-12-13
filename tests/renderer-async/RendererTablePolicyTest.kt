package renderer.policy

import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererExclusionSnapshot
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.prepareRendererTask

object RendererTablePolicyTest {
    @JvmStatic
    fun main(args: Array<String>) {
        val absent = RendererExclusionSnapshot(null)
        check(absent.allows("plain") { error("no config should skip registry lookup") })
        var conversions = 0
        val ids = mutableListOf<Any>(object {
            override fun toString(): String {
                conversions++
                return "mod:first"
            }
        })
        val first = RendererExclusionSnapshot(ids)
        ids[0] = "mod:second"
        val second = RendererExclusionSnapshot(ids)
        repeat(10) {
            check(!first.allows("first") { "mod:$it" })
            check(first.allows("second") { "mod:$it" })
            check(second.allows("first") { "mod:$it" })
            check(!second.allows("second") { "mod:$it" })
            check(first.allows("unknown") { null })
        }
        check(conversions == 1)

        var calls = 0
        val create = { ++calls }
        val default = prepareRendererTask<Unit, Int>(true, null, { error("unexpected override") }, create)
        check(calls == 0)
        check(checkNotNull(default).invoke() == 1)
        check(prepareRendererTask(false, Unit, { error("async disabled") }, create) == null)
        check(prepareRendererTask(true, Unit, { null }, create) == null)
        val task = { 42 }
        val prepared = prepareRendererTask(true, Unit, { task }, create)
        check(prepared === task && calls == 1)
        println("PASS exclusion snapshots and async provider policies")
    }
}
