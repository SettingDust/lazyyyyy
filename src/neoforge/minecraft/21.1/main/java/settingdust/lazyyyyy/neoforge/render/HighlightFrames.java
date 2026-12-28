package settingdust.lazyyyyy.neoforge.render;

/** Render-thread state. A new or resized chain needs a real clear, even with no selection. */
public final class HighlightFrames {
    private boolean dirty = true;
    private boolean idle;

    public void invalidate() {
        dirty = true;
        idle = false;
    }

    public boolean skipClear(boolean active) {
        idle = !active && !dirty;
        dirty = active;
        return idle;
    }

    public boolean skipDepth() {
        return idle;
    }
}
