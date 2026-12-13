package settingdust.lazyyyyy.minecraft.entity_model_features

import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.TypeInsnNode

object RootBindingPatch {
    private const val ROOT = "traben/entity_model_features/models/parts/EMFModelPartRoot"
    private const val BINDING = "settingdust/lazyyyyy/minecraft/entity_model_features/ModelRootBinding"

    fun applyTo(target: ClassNode) {
        for (method in target.methods) {
            val code = method.instructions
            for (field in code.toArray()) {
                if (field !is FieldInsnNode || field.owner != "traben/entity_model_features/EMFManager" ||
                    field.name != "lastCreatedRootModelPart" || field.desc != "L$ROOT;"
                ) continue

                when (field.opcode) {
                    Opcodes.GETSTATIC -> {
                        code.insertBefore(field, MethodInsnNode(Opcodes.INVOKESTATIC, BINDING, "get", "()Ljava/lang/Object;", false))
                        code.set(field, TypeInsnNode(Opcodes.CHECKCAST, ROOT))
                    }
                    Opcodes.PUTSTATIC -> code.set(field, MethodInsnNode(
                        Opcodes.INVOKESTATIC, BINDING, "set", "(Ljava/lang/Object;)V", false
                    ))
                }
            }
        }
    }
}
