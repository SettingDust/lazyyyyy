import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicInteger
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.BatchRendererMap

object BatchRendererMapTest {
    private val models = mapOf("wide" to Any(), "slim" to Any())

    @JvmStatic
    fun main(args: Array<String>) {
        reentryAndFailure()
        concurrentLookups()
        println("BatchRendererMapTest passed")
    }

    private fun reentryAndFailure() {
        var attempts = 0
        val events = mutableListOf<String>()
        val factoryFailure = IllegalStateException("factory")
        val listenerFailure = IllegalStateException("listener")
        lateinit var table: Map<String, Any>
        table = BatchRendererMap("player", models.keys, {}, {
            if (++attempts == 1) throw factoryFailure
            models
        }) { created ->
            created.forEach { (key, value) ->
                events += key
                check(table[key] === value)
                check(table["slim"] === models["slim"])
                if (key == "slim") throw listenerFailure
            }
        }
        check(table.size == 2 && table.keys.toList() == models.keys.toList())
        check(table.entries.first().key == "wide" && "slim" in table)
        check(table["unknown"] == null && attempts == 0)
        check(runCatching { table["wide"] }.exceptionOrNull() === factoryFailure)
        check(events.isEmpty())
        check(runCatching { table["wide"] }.exceptionOrNull() === listenerFailure)
        check(table == models && table["wide"] === models["wide"])
        check(attempts == 2 && events == listOf("wide", "slim"))
    }

    private fun concurrentLookups() {
        val calls = AtomicInteger()
        val notifications = AtomicInteger()
        val constructing = CountDownLatch(1)
        val secondReader = CountDownLatch(1)
        val published = CountDownLatch(1)
        val readerReturned = CountDownLatch(1)
        val table = BatchRendererMap("player", models.keys, {}, {
            calls.incrementAndGet()
            constructing.countDown()
            check(secondReader.await(5, SECONDS))
            models
        }) {
            notifications.incrementAndGet()
            published.countDown()
            // The other reader must see the cached table before this listener returns.
            check(readerReturned.await(5, SECONDS))
        }
        val pool = Executors.newFixedThreadPool(2) { task -> Thread(task).apply { isDaemon = true } }
        try {
            val readers = models.keys.map { key ->
                pool.submit {
                    if (key == "slim") {
                        check(constructing.await(5, SECONDS))
                        secondReader.countDown()
                    }
                    check(table[key] === models[key])
                    readerReturned.countDown()
                }
            }
            check(published.await(5, SECONDS))
            readers.forEach { it.get(5, SECONDS) }
            check(calls.get() == 1 && notifications.get() == 1)
        } finally {
            pool.shutdownNow()
        }
    }
}
