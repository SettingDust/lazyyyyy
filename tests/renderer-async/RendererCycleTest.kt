import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicIntegerArray
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.util.Event

object RendererCycleTest {
    @JvmStatic
    fun main(args: Array<String>) {
        // Daemon workers let a broken implementation exit after the watchdog fails.
        val pool = Executors.newFixedThreadPool(3) { task -> Thread(task).apply { isDaemon = true } }
        try {
            repeat(100) {
                for (size in 2..3) {
                    val calls = AtomicIntegerArray(size)
                    val events = AtomicIntegerArray(size)
                    val event = Event<(Int, Any) -> Unit> { { key, _ -> events.incrementAndGet(key) } }
                    val entered = CountDownLatch(size)
                    lateinit var tables: List<Map<Int, Any>>
                    tables = List(size) { key ->
                        // Each key has its own table: detection must span distinct maps.
                        LazyRendererMap.create("cycle", mapOf(key to key), { true }, event, {}) { index ->
                            val attempt = calls.incrementAndGet(index)
                            if (attempt == 1) {
                                entered.countDown()
                                check(entered.await(5, SECONDS)) { "Missing constructor" }
                            }
                            // First form a ring, then retry with the last edge removed.
                            if (index + 1 < size) tables[index + 1].getValue(index + 1)
                            else if (attempt == 1) tables[0].getValue(0)
                            else Any()
                        }
                    }
                    val failures = tables.mapIndexed { key, table ->
                        pool.submit<Throwable?> { runCatching { table.getValue(key) }.exceptionOrNull() }
                    }.map { it.get(5, SECONDS) }
                    val cause = failures.first()
                    check(cause is IllegalStateException && cause.message == "Cyclic renderer construction across threads")
                    check(failures.all { it === cause })
                    check(tables.indices.all { calls[it] == 1 && events[it] == 0 })

                    val results = tables.mapIndexed { key, table ->
                        pool.submit<Any> { table.getValue(key) }
                    }.map { it.get(5, SECONDS) }
                    check(results.all { it === results.first() })
                    check(tables.indices.all { tables[it].getValue(it) === results[it] && calls[it] == 2 && events[it] == 1 })
                }
            }
        } finally {
            pool.shutdownNow()
        }
        println("RendererCycleTest passed: 100 two- and three-thread cycles with acyclic retries")
    }
}
