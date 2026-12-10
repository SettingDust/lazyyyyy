import org.objectweb.asm.tree.ClassNode;
import settingdust.lazyyyyy.faster_mixin.util.ClassNodeReader;

public class ReaderFlagsTest {
    static final class ModernProvider extends LegacyProvider {
        int flags = -1;

        @Override
        public ClassNode getClassNode(String name, boolean runTransformers, int flags) {
            if (!name.equals("Example") || !runTransformers) throw new AssertionError("arguments changed");
            this.flags = flags;
            return null;
        }
    }

    public static void main(String[] args) throws Exception {
        ModernProvider modern = new ModernProvider();
        LegacyProvider legacy = new LegacyProvider();
        for (int flags : new int[] {0, 8}) {
            ClassNodeReader.read(modern, "Example", true, flags);
            if (modern.flags != flags || modern.calls != 0) throw new AssertionError("modern flags=" + flags);
            ClassNodeReader.read(legacy, "Example", false, flags);
        }
        if (legacy.calls != 2) throw new AssertionError("legacy calls=" + legacy.calls);
        System.out.println("PASS: modern flags 0/8 preserved; legacy used two-argument fallback twice");
    }
}
