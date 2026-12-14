import com.bawnorton.mixinsquared.selector.DynamicSelectorHandler
import org.objectweb.asm.ClassReader
import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodInsnNode
import org.spongepowered.asm.mixin.injection.selectors.ElementNode
import org.spongepowered.asm.mixin.injection.struct.MemberInfo
import org.spongepowered.asm.util.asm.MethodNodeEx
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererConstruction
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererSlot
import java.util.jar.JarFile
import kotlin.concurrent.thread

private fun AnnotationNode.value(key: String) = values.chunked(2).single { it.first() == key }.last()

private fun checkWrapper(path: String, expected: Boolean, compat: ClassNode) {
    val handler = compat.methods.single { it.name.endsWith("allowOwnLayer") }
    val target = handler.visibleAnnotations.single { it.desc.endsWith("/TargetHandler;") }
    val modify = handler.visibleAnnotations.single { it.desc.endsWith("/ModifyExpressionValue;") }
    check(modify.value("method") == listOf("@MixinSquared:Handler") && modify.value("require") == 0)
    val at = (modify.value("at") as List<*>).single() as AnnotationNode
    val mixin = target.value("mixin") as String
    val selector = DynamicSelectorHandler(mixin, MemberInfo(target.value("name") as String, null, null as String?),
        target.value("prefix") as String, false)
    val node = ClassNode()
    JarFile(path).use { jar ->
        val entry = jar.getJarEntry(mixin.replace('.', '/') + ".class")
        jar.getInputStream(entry).use { ClassReader(it).accept(node, 0) }
    }
    val method = node.methods.singleOrNull { it.name == "handleOffThreadLayerAdd" }
    check((method != null) == expected)
    if (method == null) return
    val merged = MethodNodeEx(method.access, method.name, method.desc, null, null, null)
    merged.name = "wrapMethod\$test\$" + method.name
    val element = ElementNode.of(node, merged)
    check(!selector.match(element).isMatch)
    merged.visibleAnnotations = mutableListOf(AnnotationNode(
        "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;"
    ).apply { visit("mixin", mixin) })
    check(selector.match(element).isExactMatch)
    val calls = method.instructions.filterIsInstance<MethodInsnNode>()
    check(calls.count { "L${it.owner};${it.name}${it.desc}" == at.value("target") } == 1)
}

fun main(args: Array<String>) {
    val compat = ClassNode()
    JarFile(args[2]).use { jar ->
        val entry = jar.entries().asSequence().single { it.name.endsWith("/compat/modernfix/LivingEntityRendererMixin.class") }
        jar.getInputStream(entry).use { ClassReader(it).accept(compat, 0) }
    }
    checkWrapper(args[0], true, compat)
    checkWrapper(args[1], false, compat)
    val renderer = Any()
    val published = Any()
    var worker: (() -> Unit)? = null
    var notified = false
    val slot = RendererSlot({ error("unexpected sync") }, {
        RendererConstruction.constructed(renderer)
        check(RendererConstruction.owns(renderer) && !RendererConstruction.owns(published))
        RendererConstruction.run(false) {
            RendererConstruction.constructed(published)
            check(!RendererConstruction.owns(published) && !RendererConstruction.owns(renderer))
        }
        var leaked = true
        thread { leaked = RendererConstruction.owns(renderer) }.join()
        check(!leaked && RendererConstruction.owns(renderer))
        renderer
    }) { check(!RendererConstruction.owns(it)); notified = true }
    check(!slot.request { worker = it; true })
    worker!!()
    check(!RendererConstruction.owns(renderer) && !notified)
    check(slot.value === renderer && notified)
    val takeover = RendererSlot({ renderer }, {
        RendererConstruction.constructed(renderer)
        check(!RendererConstruction.owns(renderer))
        renderer
    }) {}
    check(!takeover.request { worker = it; true })
    check(takeover.value === renderer)
    worker()
    check(runCatching { RendererConstruction.run(true) {
        RendererConstruction.constructed(renderer)
        error("factory failure")
    } }.isFailure)
    check(!RendererConstruction.owns(renderer))
    println("ModernFix wrapper and construction scope passed")
}
