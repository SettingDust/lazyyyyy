package renderer.traversal

import com.sun.management.ThreadMXBean
import java.lang.management.ManagementFactory
import java.util.concurrent.ConcurrentHashMap
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.util.Event

object RendererTraversalTest {
    private val warnings = mutableListOf<String>()
    private val created = mutableListOf<String>()
    private val prepared = mutableListOf<String>()
    private val notified = mutableListOf<String>()

    private fun table(category: String): Map<String, String> {
        val event = Event<(String, String) -> Unit> { listeners ->
            { key, value -> listeners.forEach { it(key, value) } }
        }
        event += { key, _ -> notified += key }
        return LazyRendererMap.createWithAsync(
            category, linkedMapOf("a" to "A", "b" to "B"), { it == "a" }, event, warnings::add,
            { provider -> prepared.add(provider); null }
        ) { provider -> created.add(provider); provider }
    }

    private fun keys(table: Map<String, String>) = table.keys.toList()

    @JvmStatic
    fun main(args: Array<String>) {
        val map = table("entity")
        repeat(3) { check(keys(map) == listOf("a", "b")) }
        check(warnings.size == 1 && warnings.single().contains("RendererTraversalTest.keys(")) { warnings }
        val entry = map.entries.first()
        check(warnings.size == 2 && entry.key == "a")
        check(created == listOf("B") && prepared == listOf("A") && notified == listOf("b"))
        check(entry.value == "A" && entry == mapOf("a" to "A").entries.first())
        check(entry.hashCode() == ("a".hashCode() xor "A".hashCode()) && entry.toString() == "a=A")
        check(map == mapOf("a" to "A", "b" to "B") && map.values.toList() == listOf("A", "B"))
        check(created == listOf("B", "A") && notified == listOf("b", "a"))
        val count = warnings.size
        keys(table("entity"))
        check(warnings.size == count)
        keys(table("player"))
        check(warnings.size == count + 1 && warnings.last().contains("player at"))
        println("RendererTraversalTest PASS")
        if ("--bench" in args) benchmark(map)
    }

    // Same iterator shape as the old table; isolate the cost of locating a repeated traversal.
    private val reported = ConcurrentHashMap.newKeySet<String>()
    private val legacy = object : Iterable<Map.Entry<String, String>> {
        private val entries = linkedMapOf("a" to "A", "b" to "B").entries
        private fun warnOnce() {
            val caller = Throwable().stackTrace.firstOrNull {
                !it.className.startsWith(javaClass.name) &&
                    !it.className.startsWith("kotlin.") && !it.className.startsWith("java.util.")
            } ?: return
            val source = "entity at $caller"
            if (reported.add(source)) warnings.add("Renderer map traversal: $source")
        }
        override fun iterator(): Iterator<Map.Entry<String, String>> {
            warnOnce()
            return entries.iterator()
        }
    }

    private fun traverse(entries: Iterable<*>, depth: Int): Boolean =
        if (depth == 0) entries.iterator().hasNext() else traverse(entries, depth - 1)

    private fun benchmark(map: Map<String, String>) {
        val bean = ManagementFactory.getThreadMXBean() as ThreadMXBean
        val iterations = 10_000
        fun run(entries: Iterable<*>, depth: Int): Pair<Long, Long> {
            val bytes = bean.currentThreadAllocatedBytes
            val start = System.nanoTime()
            repeat(iterations) { check(traverse(entries, depth)) }
            return (System.nanoTime() - start) / iterations to (bean.currentThreadAllocatedBytes - bytes) / iterations
        }
        for (depth in listOf(4, 48)) {
            val variants = listOf(legacy, map.entries)
            repeat(3) { variants.forEach { run(it, depth) } }
            val rounds = List(7) { variants.map { run(it, depth) } }
            variants.indices.forEach { i ->
                val ns = rounds.map { it[i].first }.sorted()[3]
                val bytes = rounds.map { it[i].second }.sorted()[3]
                println("depth=$depth ${if (i == 0) "legacy" else "current"} $ns ns/op $bytes B/op")
            }
        }
    }
}