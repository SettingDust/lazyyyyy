package settingdust.lazyyyyy.neoforge.render;

public final class RenderOptimizations {
    private RenderOptimizations() {}

    public static final boolean STELLAR = enabled("stellarview");
    public static final boolean WARIUM = enabled("wariumce");
    public static final boolean KUBEJS = enabled("kubejs");

    private static boolean enabled(String mod) {
        return !Boolean.getBoolean("lazyyyyy.disable." + mod)
            && !Boolean.getBoolean("keep_rolling_core.disable." + mod);
    }
}
