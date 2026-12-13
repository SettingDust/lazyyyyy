package settingdust.lazyyyyy.minecraft.util

class Event<T>(private val invokerFactory: (List<T>) -> T) {
    private var listeners = emptyList<T>()

    @Volatile
    var invoker: T = invokerFactory(listeners)
        private set

    @Synchronized
    fun register(listener: T) {
        val updated = listeners + listener
        invoker = invokerFactory(updated)
        listeners = updated
    }

    operator fun plusAssign(listener: T) = register(listener)
}
