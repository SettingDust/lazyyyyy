package settingdust.lazyyyyy.bootstrap.util;

import java.util.Arrays;
import java.util.function.Predicate;

public enum MinecraftVersion {
    V1_20_1("1.20.1"::equals),
    V1_21(name -> name.equals("1.21") || name.startsWith("1.21.")),
    V26(name -> name.startsWith("26."));

    private final Predicate<String> matcher;

    MinecraftVersion(Predicate<String> matcher) {
        this.matcher = matcher;
    }

    public boolean matches(String versionName) {
        return matcher.test(versionName);
    }

    public boolean isCurrent() {
        return getCurrent() == this;
    }

    public void requireCurrent() {
        if (!isCurrent()) {
            throw new IllegalStateException(
                    "Expected Minecraft version " + this + ", got " + getCurrent() + " (" + getCurrentVersionName() + ")"
            );
        }
    }

    public static String getCurrentVersionName() {
        return CurrentHolder.VERSION_NAME;
    }

    public static MinecraftVersion getCurrent() {
        return CurrentHolder.CURRENT;
    }

    public static MinecraftVersion of(String versionName) {
        return Arrays.stream(values())
                .filter(v -> v.matches(versionName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported Minecraft version: " + versionName));
    }

    private static final class CurrentHolder {
        static final String VERSION_NAME = MinecraftVersionNameProvider.getInstance().currentVersionName();
        static final MinecraftVersion CURRENT = of(VERSION_NAME);
    }
}
