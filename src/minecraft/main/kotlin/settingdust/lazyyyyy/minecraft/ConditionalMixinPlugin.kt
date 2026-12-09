package settingdust.lazyyyyy.minecraft

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import settingdust.lazyyyyy.util.MinecraftVersion

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresMinecraft(val version: String)

abstract class ConditionalMixinPlugin : IMixinConfigPlugin {
    private val requiredVersion = javaClass.getAnnotation(RequiresMinecraft::class.java)?.version

    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean =
        requiredVersion == null || MinecraftVersion.getCurrentVersionName() == requiredVersion
}
