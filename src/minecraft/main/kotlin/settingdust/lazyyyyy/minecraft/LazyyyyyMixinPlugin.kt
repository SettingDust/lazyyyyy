package settingdust.lazyyyyy.minecraft

import org.apache.logging.log4j.LogManager
import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinInfo
import settingdust.lazyyyyy.minecraft.entity_model_features.RootBindingPatch
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

open class LazyyyyyMixinPlugin : ConditionalMixinPlugin() {
    companion object {
        private const val ROOT_BINDING = "settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding."
        private val PLATFORM_PREFIXES = setOf("fabric", "forge", "neoforge")
        private val MOD_REQUIRED_MIXINS = mapOf(
            "dynamic_trees" to "dynamictrees",
            "compat.structurize." to "structurize",
            "compat.botania." to "botania",
            "entity_model_features" to "entity_model_features"
        )
    }

    lateinit var mixinPackage: String
        private set

    val logger = LogManager.getLogger()

    init {
        LazyyyyyMixinConfig.load()
    }

    override fun onLoad(mixinPackage: String) {
        this.mixinPackage = mixinPackage
    }

    override fun getRefMapperConfig(): String? = null

    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean {
        if (LoaderAdapter.getInstance().hasEarlyErrors()) return false
        if (!super.shouldApplyMixin(targetClassName, mixinClassName)) return false
        if (!mixinClassName.startsWith(mixinPackage)) return true
        if (mixinClassName.startsWith(ROOT_BINDING) && MinecraftVersion.V26.isCurrent) return false

        var relativeName = mixinClassName.removePrefix("${mixinPackage}.")
        // Remove platform prefixes
        for (prefix in PLATFORM_PREFIXES) {
            if (relativeName.startsWith("$prefix.")) {
                relativeName = relativeName.removePrefix("$prefix.")
                break
            }
        }

        // Check if mixin requires a specific mod to be loaded
        for ([pathSegment, modId] in MOD_REQUIRED_MIXINS) {
            if (relativeName.contains(pathSegment)) {
                if (!LoaderAdapter.getInstance().isModLoaded(modId)) {
                    logger.debug("Skipping mixin '$mixinClassName': mod '$modId' is not loaded")
                    return false
                }
            }
        }

        return LazyyyyyMixinConfig.shouldApplyFeature(relativeName)
    }

    override fun acceptTargets(myTargets: Set<String>, otherTargets: Set<String>) {}

    override fun getMixins() = emptyList<String>()

    override fun preApply(
        targetClassName: String,
        targetClass: ClassNode,
        mixinClassName: String,
        mixinInfo: IMixinInfo
    ) {
    }

    override fun postApply(
        targetClassName: String,
        targetClass: ClassNode,
        mixinClassName: String,
        mixinInfo: IMixinInfo
    ) {
        // The EMF constructor callback is only present after Mixin has merged it into Model.
        if (mixinClassName.startsWith(ROOT_BINDING)) RootBindingPatch.applyTo(targetClass)
    }
}
