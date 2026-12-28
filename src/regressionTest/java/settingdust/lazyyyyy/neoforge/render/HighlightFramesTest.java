package settingdust.lazyyyyy.neoforge.render;

import org.junit.Test;
import static org.junit.Assert.*;

public class HighlightFramesTest {
    private final HighlightFrames frames = new HighlightFrames();

    private void frame(boolean active, boolean skip) {
        assertEquals(skip, frames.skipClear(active));
        assertEquals(skip, frames.skipDepth());
    }

    @Test public void firstFrameAndResizeClearEvenWhenIdle() {
        assertFalse(frames.skipDepth());
        frame(false, false);
        frame(false, true);
        frames.invalidate();
        assertFalse(frames.skipDepth());
        frame(false, false);
        frame(false, true);
    }

    @Test public void clearOnceAfterLastHighlight() {
        frame(false, false);
        frame(false, true);
        frame(true, false);
        frame(true, false);
        frame(false, false);
        frame(false, true);
    }

    @Test public void selectionBetweenSkyAndEntityPassRestoresDepthAndNextClear() {
        frame(false, false);
        assertTrue(frames.skipClear(false));
        frames.invalidate();
        assertFalse(frames.skipDepth());
        frame(false, false);
        frame(false, true);
    }
}
