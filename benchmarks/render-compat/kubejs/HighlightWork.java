import settingdust.lazyyyyy.neoforge.render.HighlightFrames;

/** Counts method bodies allowed to run, not OpenGL commands or GPU time. */
public class HighlightWork {
    private static final int FRAMES = 10_000;

    public static void main(String[] args) {
        for (String scenario : new String[]{"idle", "active", "burst", "late-selection", "resize"}) {
            HighlightFrames state = new HighlightFrames();
            int clears = 0, depths = 0;
            for (int i = 0; i < FRAMES; i++) {
                int phase = i % 100;
                boolean active = scenario.equals("active") || scenario.equals("burst") && phase < 10;
                boolean late = scenario.equals("late-selection") && phase == 50;
                if (scenario.equals("resize") && phase == 50) state.invalidate();
                if (!state.skipClear(active)) clears++;
                if (late || active) state.invalidate(); // Before the drawing callback.
                if (!state.skipDepth() || active || late) depths++;
            }
            int expectedClear = switch (scenario) {
                case "idle" -> 1; case "active" -> FRAMES; case "burst" -> 1100;
                default -> 101;
            };
            int expectedDepth = expectedClear + (scenario.equals("late-selection") ? 100 : 0);
            if (clears != expectedClear || depths != expectedDepth) throw new AssertionError(scenario);
            System.out.printf("%-16s baseline %d/%d optimized %d/%d%n", scenario, FRAMES, FRAMES, clears, depths);
        }
    }
}
