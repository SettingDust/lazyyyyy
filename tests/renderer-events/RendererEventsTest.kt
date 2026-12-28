import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.util.Event

fun main() {
    val callbacks = mutableListOf<String>()
    val calls = mutableListOf<String>()
    val event = Event<(String, Any) -> Unit> { listeners ->
        { key, value -> listeners.forEach { it(key, value) } }
    }
    event.invoker("empty", Any())
    event.register { key, _ -> callbacks += "first:$key" }
    event += { key, _ -> callbacks += "second:$key" }
    fun reload() = LazyRendererMap.create(
        "entity", linkedMapOf("a" to "A", "b" to "B", "c" to "C"),
        { it != "b" }, event, {}
    ) { provider -> calls += provider; Any() }

    val table = reload()
    check(callbacks == listOf("first:b", "second:b"))
    val a = table.getValue("a")
    check(table["a"] === a)
    val snapshot = java.util.Map.copyOf(table)
    check(calls == listOf("B", "A", "C") && snapshot == table && snapshot["a"] === a)
    check(callbacks == listOf("b", "a", "c").flatMap { listOf("first:$it", "second:$it") })
    check(reload()["a"] !== a && calls.size == 5)
    check(table["a"] === a && calls.size == 5)
    lateinit var nested: Map<String, Any>
    var notified = 0
    event += { key, renderer ->
        notified++
        check(nested[key] === renderer)
    }
    nested = LazyRendererMap.create("nested", mapOf("a" to "A"), { true }, event, {}) { Any() }
    check(nested["a"] === nested["a"] && notified == 1)
    println("PASS")
}
