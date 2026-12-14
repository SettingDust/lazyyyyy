package settingdust.lazyyyyy.bootstrap.faster_mixin.transformer;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.transformer.ClassInfo;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import settingdust.lazyyyyy.bootstrap.faster_mixin.util.ClassNodeReader;

import java.io.IOException;

@Mixin(ClassInfo.class)
public class ClassInfoTransformer {
    @Dynamic
    @Redirect(
            method = "forName",
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/spongepowered/asm/service/IClassBytecodeProvider;getClassNode(Ljava/lang/String;ZI)Lorg/objectweb/asm/tree/ClassNode;"))
    private static ClassNode lazyyyyy$backport(
            IClassBytecodeProvider instance,
            String name,
            boolean runTransformers,
            int readerFlags) throws IOException, ClassNotFoundException {
        return ClassNodeReader.read(instance, name, runTransformers, readerFlags);
    }
}
