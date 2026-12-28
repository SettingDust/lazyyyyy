package settingdust.lazyyyyy.minecraft

import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinInfo
import settingdust.lazyyyyy.minecraft.entity_model_features.RootBindingPatch
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter

open class LazyyyyyMixinPlugin : ConditionalMixinPlugin() {
    companion object {
        private const val ROOT_BINDING = "settingdust.lazyyyyy.mixin.compat.entity_model_features.root_binding."
        private val PLATFORM_PREFIXES = setOf("fabric", "forge", "neoforge")
    }

    lateinit var mixinPackage: String
        private set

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

        var relativeName = mixinClassName.removePrefix("${mixinPackage}.")
        // Remove platform prefixes
        for (prefix in PLATFORM_PREFIXES) {
            if (relativeName.startsWith("$prefix.")) {
                relativeName = relativeName.removePrefix("$prefix.")
                break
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
