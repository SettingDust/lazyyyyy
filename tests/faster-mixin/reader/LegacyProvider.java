import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.service.IClassBytecodeProvider;

// Compile against 0.8.5 so this class has no implementation of the newer overload.
class LegacyProvider implements IClassBytecodeProvider {
    final ClassNode generated = new ClassNode();
    final NoSuchMethodError failure = new NoSuchMethodError("inside provider");
    int calls;
    String name;
    boolean transformers;
    int flags;

    @Override
    public ClassNode getClassNode(String name) {
        throw new AssertionError("Unexpected single-argument read");
    }

    @Override
    public ClassNode getClassNode(String name, boolean transformers) {
        return record(name, transformers, -1);
    }

    ClassNode record(String name, boolean transformers, int flags) {
        calls++;
        this.name = name;
        this.transformers = transformers;
        this.flags = flags;
        if (name.equals("fail")) throw failure;
        return generated;
    }
}
