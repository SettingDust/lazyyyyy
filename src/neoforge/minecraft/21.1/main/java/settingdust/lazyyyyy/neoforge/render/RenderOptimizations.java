package settingdust.lazyyyyy.neoforge.render;

import net.neoforged.fml.ModList;

/** Only bypass work for implementations whose complete render paths were checked. */
public final class RenderOptimizations {
    private RenderOptimizations() {}

    public static final boolean STELLAR = enabled("stellarview", "0.5.3");
    public static final boolean WARIUM = enabled("wariumce", "1.0.4");
    public static final boolean KUBEJS = enabled("kubejs", "2101.7.2-build.381");

    private static boolean enabled(String mod, String version) {
        return !Boolean.getBoolean("lazyyyyy.disable." + mod)
            && !Boolean.getBoolean("keep_rolling_core.disable." + mod)
            && ModList.get().getModContainerById(mod)
                .map(container -> version.equals(container.getModInfo().getVersion().toString()))
                .orElse(false);
    }
}
