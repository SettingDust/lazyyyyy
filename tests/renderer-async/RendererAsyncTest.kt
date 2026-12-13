import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicInteger
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.util.Event

import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererTaskScheduler

private fun <K : Any, R : Any> LazyRendererMap<K, R>.requestForRendering(
    key: K, executor: Executor
): Boolean = requestForRendering(key, RendererTaskScheduler { task ->
    try { executor.execute(task); true } catch (_: RejectedExecutionException) { false }
})


private typealias Table = LazyRendererMap<String, Any>

private fun table(onCreate: (Any) -> Unit = {}, factory: () -> Any): Table {
    val event = Event<(String, Any) -> Unit> { listeners ->
        { key, value -> listeners.forEach { it(key, value) } }
    }
    event += { key, value -> check(key == "a"); onCreate(value) }
    return LazyRendererMap.createWithAsync("test", mapOf("a" to factory), { true }, event, {}, { it }) { it() } as Table
}

private class Queue : Executor {
    val tasks = ArrayDeque<Runnable>()
    override fun execute(command: Runnable) { tasks.addLast(command) }
    fun drain() = tasks.removeFirst().run()
}

private fun queueAndTakeover() {
    val queue = Queue()
    var calls = 0
    var events = 0
    lateinit var map: Table
    map = table({
        events++
        check(map["a"] === it && map.requestForRendering("a", queue))
    }) { calls++; Any() }
    check(map.requestForRendering("unknown", queue) && map["unknown"] == null)
    check(!map.requestForRendering("a", Executor { throw RejectedExecutionException() }))
    check(!map.requestForRendering("a", Executor { it.run() })) // Caller-runs saturation policy.
    repeat(5) { check(!map.requestForRendering("a", queue)) }
    check(queue.tasks.size == 1 && calls == 0)
    val value = map.getValue("a")
    check(events == 1 && calls == 1)
    queue.drain()
    check(map.requestForRendering("a", queue) && map.entries.single().value === value)
    check(events == 1 && calls == 1 && queue.tasks.isEmpty())
}

private fun failures() {
    val queue = Queue()
    val failure = IllegalArgumentException()
    var calls = 0
    var events = 0
    val map = table({ events++; throw failure }) {
        if (++calls <= 2) throw failure
        Any()
    }
    repeat(3) { attempt ->
        check(!map.requestForRendering("a", queue))
        queue.drain()
        check(runCatching {
            if (attempt == 1) map.getValue("a") else map.requestForRendering("a", queue)
        }.exceptionOrNull() === failure)
    }
    check(map.requestForRendering("a", queue) && map.getValue("a") === map["a"])
    check(events == 1 && calls == 3)
    lateinit var recursive: Table
    recursive = table { recursive.getValue("a") }
    check(!recursive.requestForRendering("a", queue))
    queue.drain()
    repeat(2) {
        check(runCatching { recursive.getValue("a") }.exceptionOrNull()?.message == "Recursive renderer construction")
    }
}

private fun concurrent() {
    val pool = Executors.newFixedThreadPool(5) { Thread(it).apply { isDaemon = true } }
    try {
        val main = Thread.currentThread()
        val old = table({ error("stale worker published") }) { Any() }
        val queue = Queue()
        check(!old.requestForRendering("a", queue))
        var published: Any? = null
        val fresh = table({ check(Thread.currentThread() === main); published = it }) {
            check(Thread.currentThread() !== main)
            Any()
        }
        check(!fresh.requestForRendering("a", queue))
        pool.submit { queue.drain(); queue.drain() }.get(5, SECONDS)
        check(published == null && fresh.requestForRendering("a", queue))
        check(published === fresh.getValue("a"))

        repeat(100) { round ->
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            val events = AtomicInteger()
            val calls = AtomicInteger()
            val map = table({ events.incrementAndGet() }) {
                calls.incrementAndGet()
                entered.countDown()
                check(release.await(5, SECONDS))
                Any()
            }
            if (round % 2 == 0) check(!map.requestForRendering("a", pool))
            val readers = List(4) { pool.submit<Any> { map.getValue("a") } }
            check(entered.await(5, SECONDS))
            check(!map.requestForRendering("a", pool)) // Must return before release, even with a sync owner.
            release.countDown()
            map.requestForRendering("a", pool)
            val results = readers.map { it.get(5, SECONDS) }
            check(results.all { it === map["a"] } && calls.get() == 1 && events.get() == 1)
        }
    } finally {
        pool.shutdownNow()
    }
}

fun main() {
    val queue = Queue()
    val prepared = mutableListOf<String>()
    val event = Event<(String, String) -> Unit> { { _, _ -> } }
    val mixed = LazyRendererMap.createWithAsync("test", listOf("sync", "async", "eager", "query").associateWith { it },
        { it != "eager" }, event, {}, { key ->
            prepared += key
            if (key == "sync") null else ({ "worker:$key" })
        }) { "caller:$it" } as LazyRendererMap<String, String>
    check(prepared == listOf("sync", "async", "query"))
    check(mixed.requestForRendering("sync", queue) && queue.tasks.isEmpty())
    check(mixed["sync"] == "caller:sync" && mixed["query"] == "caller:query")
    check(!mixed.requestForRendering("async", queue))
    queue.drain()
    check(mixed.requestForRendering("async", queue) && mixed["async"] == "worker:async")

    queueAndTakeover()
    failures()
    concurrent()
    println("PASS renderer async slots (100 contention rounds)")
}
