package settingdust.lazyyyyy.forge.lazy_event_listener_lists;

import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CASM;
import org.objectweb.asm.tree.ClassNode;

@CTransformer(name = "net.minecraftforge.eventbus.ListenerList")
public final class ListenerListTransformer {
    @CASM
    public static void transform(ClassNode target) throws ReflectiveOperationException {
        // ClassTransform isolates @CASM in its own loader. Resolve the Feature and template
        // in the game layer, never from EventBus or the isolated callback class.
        var loader = Thread.currentThread().getContextClassLoader();
        Class.forName("settingdust.lazyyyyy.forge.lazy_event_listener_lists.ListenerListPatch", true, loader)
                .getMethod("apply", ClassNode.class).invoke(null, target);
    }
}
