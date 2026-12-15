package settingdust.lazyyyyy.minecraft

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.service.MixinService
import org.spongepowered.asm.util.Annotations
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresMinecraft(vararg val value: MinecraftVersion)

abstract class ConditionalMixinPlugin : IMixinConfigPlugin {
    private val requiredVersions = javaClass.getAnnotation(RequiresMinecraft::class.java)?.value

    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean {
        if (requiredVersions?.none { it.isCurrent } == true) return false

        // Read metadata without defining the mixin or resolving its version-specific target.
        val node = MixinService.getService().bytecodeProvider.getClassNode(mixinClassName, false)
        val requirement = Annotations.getVisible(node, RequiresMinecraft::class.java) ?: return true
        // ASM stores each enum as [descriptor, name]. Avoid mutating the provider’s annotation list.
        val versions = Annotations.getValue<List<Array<String>>>(requirement, "value")
        return versions.any { MinecraftVersion.valueOf(it[1]).isCurrent }
    }
}
