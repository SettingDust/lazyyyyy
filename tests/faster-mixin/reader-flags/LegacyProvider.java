import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.IClassBytecodeProvider;

// Compile against Mixin 0.8.5; run this same class against the 0.8.7 interface.
public class LegacyProvider implements IClassBytecodeProvider {
    public int calls;

    @Override
    public ClassNode getClassNode(String name) { throw new AssertionError("one-argument call"); }

    @Override
    public ClassNode getClassNode(String name, boolean runTransformers) {
        if (!name.equals("Example") || runTransformers) throw new AssertionError("arguments changed");
        calls++;
        return null;
    }
}
