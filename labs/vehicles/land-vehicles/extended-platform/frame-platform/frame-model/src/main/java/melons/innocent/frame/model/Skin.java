package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/** A skin put together four corners at a time: flat, or lit as part of something round. */
public final class Skin {

    private final Forming forming = new Forming(new Vec3(0, 0, 0));

    /** A corner of it: where it is, and which way the surface faces there. */
    public record Corner(Vec3 at, Vec3 facing) {
    }

    /** A piece with these corners, round. */
    public void round(final Corner a, final Corner b, final Corner c, final Corner d) {
        three(a, b, c);
        three(a, c, d);
    }

    /** A flat piece with these corners, round, facing {@code out}. */
    public void flat(final Vec3 out, final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        round(new Corner(a, out), new Corner(b, out), new Corner(c, out), new Corner(d, out));
    }

    /** A piece with three corners. */
    public void three(final Corner a, final Corner b, final Corner c) {
        forming.faced(forming.point(a.at(), a.facing()), forming.point(b.at(), b.facing()),
                forming.point(c.at(), c.facing()));
    }

    /** What has been put together. */
    public Mesh formed() {
        return forming.formed();
    }
}
