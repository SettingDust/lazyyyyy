import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicInteger
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.LazyRendererMap
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.BatchRendererMap
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererGeneration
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
    return LazyRendererMap.createWithAsync("test", mapOf("a" to factory), { true }, event, {}, { it }, { it() }) as Table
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

private fun reloadTransition() {
    class ConcreteRenderer(val key: String)
    val queue = Queue()
    val calls = mutableListOf<String>()
    val published = mutableListOf<String>()
    val event = Event<(String, Any) -> Unit> { { key, value ->
        check((value as ConcreteRenderer).key == key)
        published += key
    } }
    val keys = listOf("cached", "done", "queued", "cold", "sync")
    fun construct(key: String): Any { calls += key; return ConcreteRenderer(key) }
    fun build() = LazyRendererMap.createWithAsync(
        "entity", keys.associateWith { it }, { true }, event, {},
        { key -> if (key == "sync") null else ({ construct(key) }) }, ::construct
    ) as Table
    val old = build()
    val cached = old.getValue("cached")
    check(!old.requestForRendering("done", queue))
    queue.drain()
    check(!old.requestForRendering("queued", queue))
    RendererGeneration.retire()
    check(old["unknown"] == null && old.requestForRendering("unknown", queue))
    check(old["cached"] === cached)
    for (key in keys.drop(1)) {
        check(!old.requestForRendering(key, queue))
        check((old.getValue(key) as ConcreteRenderer).key == key)
    }
    queue.drain()
    check(queue.tasks.isEmpty() && calls == keys)
    check(old.values.map { (it as ConcreteRenderer).key } == keys)
    check(old.entries.all { it.value === old[it.key] })
    check(published == listOf("cached"))
    val fresh = build()
    check(fresh.getValue("sync") !== old["sync"] && fresh.getValue("done") !== old["done"])
    check(published == listOf("cached", "sync", "done"))
}

private fun reloadSynchronousTables() {
    val published = mutableListOf<String>()
    val event = Event<(String, String) -> Unit> { { _, value -> published += value } }
    fun single(value: String) = LazyRendererMap.create(
        "block entity", mapOf("block" to value), { true }, event, {}, { it }
    )
    fun batch(value: String) = BatchRendererMap(
        "player", setOf("wide", "slim"), {}, { mapOf("wide" to value, "slim" to value) },
        { published += it.values }
    )
    val oldBlock = single("old")
    val oldPlayers = batch("old")
    RendererGeneration.retire()
    check(single("new").getValue("block") == "new")
    check(batch("new").getValue("wide") == "new")
    check(oldBlock.getValue("block") == "old")
    check(oldPlayers.values.toList() == listOf("old", "old"))
    check(published == listOf("new", "new", "new"))
}

private fun reloadDuringSync() {
    val pool = Executors.newFixedThreadPool(2)
    try {
        for (inListener in listOf(false, true)) {
            val generation = RendererGeneration.current
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            val renderer = Any()
            val count = AtomicInteger()
            fun pause() {
                entered.countDown()
                check(release.await(5, SECONDS))
            }
            val event = Event<(String, Any) -> Unit> { { _, _ ->
                count.incrementAndGet()
                if (inListener) pause()
            } }
            val map = LazyRendererMap.createWithAsync(
                "entity", mapOf("a" to Unit), { true }, event, {}, { null },
                { if (!inListener) pause(); renderer }
            )
            val owner = pool.submit<Any> { map.getValue("a") }
            check(entered.await(5, SECONDS))
            val reload = pool.submit { RendererGeneration.retire() }
            val deadline = System.nanoTime() + SECONDS.toNanos(5)
            while (!generation.retired && System.nanoTime() < deadline) Thread.yield()
            check(generation.retired && !reload.isDone)
            if (inListener) check(map.getValue("a") === renderer)
            release.countDown()
            check(owner.get(5, SECONDS) === renderer)
            reload.get(5, SECONDS)
            check(map.getValue("a") === renderer)
            check(count.get() == if (inListener) 1 else 0)
        }
    } finally {
        pool.shutdownNow()
    }
}

private fun concurrent() {
    reloadTransition()
    reloadSynchronousTables()
    reloadDuringSync()
    val pool = Executors.newFixedThreadPool(5) { Thread(it).apply { isDaemon = true } }
    try {
        val main = Thread.currentThread()
        val stale = AtomicInteger()
        val old = table({ error("stale worker published") }) { stale.incrementAndGet() }
        val queue = Queue()
        check(!old.requestForRendering("a", queue))
        RendererGeneration.retire()
        var published: Any? = null
        val fresh = table({ check(Thread.currentThread() === main); published = it }) {
            check(Thread.currentThread() !== main)
            Any()
        }
        check(!fresh.requestForRendering("a", queue))
        pool.submit { queue.drain(); queue.drain() }.get(5, SECONDS)
        check(stale.get() == 0 && !old.requestForRendering("a", queue))
        check(old.getValue("a") == 1 && stale.get() == 1)
        check(published == null && fresh.requestForRendering("a", queue))
        check(published === fresh.getValue("a"))

        for (takeover in listOf(false, true)) {
            val generation = RendererGeneration.current
            val started = CountDownLatch(1)
            val finish = CountDownLatch(1)
            val active = table {
                started.countDown()
                check(finish.await(5, SECONDS))
                check(RendererGeneration.current === generation)
                Any()
            }
            check(!active.requestForRendering("a", queue))
            val owner = pool.submit { if (takeover) active.getValue("a") else queue.drain() }
            check(started.await(5, SECONDS))
            val reload = pool.submit { RendererGeneration.retire() }
            val deadline = System.nanoTime() + SECONDS.toNanos(5)
            while (!generation.retired && System.nanoTime() < deadline) Thread.yield()
            check(generation.retired && !reload.isDone)
            finish.countDown()
            owner.get(5, SECONDS)
            reload.get(5, SECONDS)
            if (takeover) queue.drain()
            check(RendererGeneration.current !== generation)
            check(!active.requestForRendering("a", queue))
            check(active.getValue("a") === active["a"])
        }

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

private fun synchronousRetryAfterWorkerFailure() {
    val queue = Queue()
    val failure = IllegalStateException()
    var calls = 0
    var events = 0
    val map = table({ events++ }) {
        if (++calls == 1) throw failure
        Any()
    }
    check(!map.requestForRendering("a", queue))
    queue.drain()
    check(runCatching { map.getValue("a") }.exceptionOrNull() === failure)
    check(events == 0)
    val value = map.getValue("a")
    check(map["a"] === value && calls == 2 && events == 1)
}

private fun crossKeyCallbacks() {
    val pool = Executors.newFixedThreadPool(2) { Thread(it).apply { isDaemon = true } }
    try {
        for (async in listOf(true, false)) {
            val entered = CountDownLatch(2)
            val values = mapOf("a" to Any(), "b" to Any())
            val events = AtomicInteger()
            lateinit var map: Table
            val event = Event<(String, Any) -> Unit> { listeners ->
                { key, value -> listeners.forEach { it(key, value) } }
            }
            event += { key, value ->
                events.incrementAndGet()
                check(values[key] === value)
                entered.countDown()
                check(entered.await(5, SECONDS))
                val other = if (key == "a") "b" else "a"
                check(map.getValue(other) === values[other])
            }
            map = LazyRendererMap.createWithAsync("test", values, { true }, event, {}, { { it } }) { it } as Table
            if (async) {
                val queue = Queue()
                values.keys.forEach { check(!map.requestForRendering(it, queue)) }
                repeat(2) { queue.drain() }
            }
            val reads = values.keys.map { key -> pool.submit { check(map.getValue(key) === values[key]) } }
            reads.forEach { it.get(5, SECONDS) }
            check(events.get() == 2)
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
    synchronousRetryAfterWorkerFailure()
    concurrent()
    crossKeyCallbacks()
    println("PASS renderer async slots (100 contention rounds)")
}
