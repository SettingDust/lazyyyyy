package settingdust.lazyyyyy.minecraft.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.Test;
import static org.junit.Assert.*;

public class SkyClipTest {
    private final SkyClip clip = new SkyClip();
    private final Matrix4f vertex = new Matrix4f(), view = new Matrix4f(), projection = new Matrix4f();

    private boolean outside(float x, float y, float z, float size) {
        return clip.outside(vertex, view, projection, new Vector3f(x-size,y-size,z), new Vector3f(x+size,y-size,z),
            new Vector3f(x+size,y+size,z), new Vector3f(x-size,y+size,z));
    }

    @Test public void requireCommonPlane() {
        assertFalse(outside(0,0,0,2));
        assertFalse(outside(1.1f,0,0,.2f));
        assertFalse(outside(1.20001f,0,0,.2f));
        for (int sign : new int[]{-1,1}) {
            assertTrue(outside(2*sign,0,0,.1f));
            assertTrue(outside(0,2*sign,0,.1f));
        }
        assertFalse(outside(Float.NaN,2,0,.1f));
    }

    @Test public void composeInSubmissionOrder() {
        vertex.translate(3,0,0);
        view.rotateZ((float)Math.PI/2).translate(-3,0,0);
        assertFalse(outside(0,0,0,.1f));
        view.identity();
        assertTrue(outside(0,0,0,.1f));
    }

    @Test public void perspectiveAndChangingFov() {
        projection.setPerspective((float)Math.toRadians(90),1,.1f,500);
        assertTrue(outside(0,0,100,1));
        assertFalse(outside(0,0,-100,1));
        assertFalse(outside(75,0,-100,1));
        projection.setPerspective((float)Math.toRadians(30),1,.1f,500);
        assertTrue(outside(75,0,-100,1));
    }
}
