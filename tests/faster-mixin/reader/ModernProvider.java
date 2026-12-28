import org.objectweb.asm.tree.ClassNode;

// Like AsyncParticles, expose both overloads even when running with the old interface.
class ModernProvider extends LegacyProvider {
    @Override
    public ClassNode getClassNode(String name, boolean transformers, int flags) {
        return record(name, transformers, flags);
    }
}
