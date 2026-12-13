package settingdust.lazyyyyy.minecraft.entity_model_features

object ModelRootBinding {
    private val root = ThreadLocal<Any>()

    @JvmStatic fun get(): Any? = root.get()

    @JvmStatic fun set(value: Any?) {
        if (value == null) root.remove() else root.set(value)
    }
}
