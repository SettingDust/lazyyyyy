package settingdust.lazyyyyy.forge.minecraft

/** The optional renderer installs its reset hook only when its class is initialized. */
object StructurizeRenderer {
    @JvmStatic var beforeReload: Runnable? = null
}
