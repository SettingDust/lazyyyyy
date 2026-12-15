package settingdust.lazyyyyy.bootstrap.util;

import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion.Range;
import java.util.List;

public final class MinecraftVersionTest {
    record Provider(String name, Range range) {}

    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void rejects(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (expected.isInstance(e)) return;
            throw e;
        }
        throw new AssertionError("Expected " + expected);
    }

    public static void main(String[] args) {
        check(MinecraftVersion.of("1.20.1") == MinecraftVersion.V1_20_1, "exact family");
        check(MinecraftVersion.of("1.21.10") == MinecraftVersion.V1_21, "patch");
        check(MinecraftVersion.of("26.1.2") == MinecraftVersion.V26_1, "first baseline");
        check(MinecraftVersion.of("26.2") == MinecraftVersion.V26_2, "extractor");
        check(MinecraftVersion.of("26.3") == MinecraftVersion.V26_2, "reuse extractor");
        check(MinecraftVersion.of("26.4.1") == MinecraftVersion.V26_4, "registry");
        check(MinecraftVersion.V26.matches("26.3") && !MinecraftVersion.V26.matches("26.5"), "shared range");
        for (String bad : List.of("1.20.10", "1.22", "26.0", "26.5", "26.10", "27", "26.2-rc1", "26..2")) {
            for (var family : MinecraftVersion.values()) check(!family.matches(bad), bad);
            rejects(IllegalArgumentException.class, () -> MinecraftVersion.of(bad));
        }
        rejects(IllegalArgumentException.class, () -> Range.between("26.2", "26.2"));
        // Synthetic wider ranges exercise ordering independently of the supported families.
        var old = new Provider("old", Range.between("26.1", "27"));
        var gui = new Provider("gui", Range.between("26.2", "27"));
        var fix = new Provider("fix", Range.exact("26.2"));
        var later = new Provider("later", Range.between("26.10", "27"));
        for (var list : List.of(List.of(old, gui, fix, later), List.of(later, fix, gui, old))) {
            check(MinecraftVersion.select("26.1.2", list, Provider::range) == old, "lower bound");
            check(MinecraftVersion.select("26.2", list, Provider::range) == fix, "exact override");
            check(MinecraftVersion.select("26.2.0", list, Provider::range) == fix, "trailing zero");
            check(MinecraftVersion.select("26.2.1", list, Provider::range) == gui, "patch fallback");
            check(MinecraftVersion.select("26.9", list, Provider::range) == gui, "numeric order");
            check(MinecraftVersion.select("26.10", list, Provider::range) == later, "new baseline");
            rejects(IllegalArgumentException.class, () -> MinecraftVersion.select("27", list, Provider::range));
        }
        var duplicate = new Provider("duplicate", Range.since("26.1"));
        var overlap = List.of(old, duplicate, gui);
        rejects(IllegalStateException.class, () -> MinecraftVersion.select("26.1", overlap, Provider::range));
        check(MinecraftVersion.select("26.3", overlap, Provider::range) == gui, "ignore lower tie");
        System.out.println("PASS MinecraftVersion");
    }
}
