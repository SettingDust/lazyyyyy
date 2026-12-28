package settingdust.lazyyyyy.minecraft.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Reuses one vector per instance. Rejects only quads entirely outside the same side plane. */
public final class SkyClip {
    private final Vector4f point = new Vector4f();

    public boolean outside(Matrix4f vertex, Matrix4f view, Matrix4f projection,
                           Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        int planes = mask(vertex, view, projection, a);
        if (planes == 0) return false;
        planes &= mask(vertex, view, projection, b);
        if (planes == 0) return false;
        planes &= mask(vertex, view, projection, c);
        return planes != 0 && (planes & mask(vertex, view, projection, d)) != 0;
    }

    private int mask(Matrix4f vertex, Matrix4f view, Matrix4f projection, Vector3f corner) {
        point.set(corner, 1f).mul(vertex);
        // BufferBuilder stores only the transformed XYZ position.
        point.w = 1f;
        point.mul(view).mul(projection);
        if (!point.isFinite()) return 0;
        float edge = point.w + Math.max(0.001f, Math.abs(point.w) * 0.0001f);
        return (point.x < -edge ? 1 : 0) | (point.x > edge ? 2 : 0)
             | (point.y < -edge ? 4 : 0) | (point.y > edge ? 8 : 0);
    }
}
