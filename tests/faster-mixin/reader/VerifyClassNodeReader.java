import settingdust.lazyyyyy.bootstrap.faster_mixin.util.ClassNodeReader;

public class VerifyClassNodeReader {
    public static void main(String[] args) throws Exception {
        var legacy = new LegacyProvider();
        var modern = new ModernProvider();
        for (boolean transformers : new boolean[]{true, false}) {
            check(legacy, transformers, -1);
            check(modern, transformers, args[0].equals("0.8.7") ? 7 : -1);
        }
        System.out.println("PASS Mixin " + args[0] + ": legacy and modern providers");
    }

    private static void check(LegacyProvider provider, boolean transformers, int expectedFlags) throws Exception {
        int before = provider.calls;
        var node = ClassNodeReader.read(provider, "generated.Mixin", transformers, 7);
        if (node != provider.generated || provider.calls != before + 1 || !"generated.Mixin".equals(provider.name)
                || provider.transformers != transformers || provider.flags != expectedFlags) {
            throw new AssertionError(provider.getClass() + " expected flags " + expectedFlags + ", got " + provider.flags);
        }
        try {
            ClassNodeReader.read(provider, "fail", transformers, 7);
            throw new AssertionError("Provider failure swallowed");
        } catch (NoSuchMethodError failure) {
            if (failure != provider.failure || provider.calls != before + 2) throw failure;
        }
    }
}
