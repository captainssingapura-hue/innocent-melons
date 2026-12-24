package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a seated figure is, and where it is asked to reach. The figure in its own frame, as the body shop has it (to
 * its right, up, ahead; its own centimetres, as it is drawn 188 cm tall), hanging free from its pelvis, the pelvis put
 * so that where it sits, under its sitting bones, is at nought. The world as the thing sat on has it: facing ahead
 * along the world's first way, up its second, as the motorcycle stands on its bench; the figure facing as the thing
 * does, its right the side the world's third way falls away to, and as large as it stands tall: so the seat's point
 * is where it sits.
 */
public final class Seating {

    /** Where a figure sits, under its sitting bones and the flesh over them, in its pelvis's frame: an estimate. */
    private static final double SIT_DOWN = -11.5;
    private static final double SIT_BACK = -2.6;
    /** How tall the figure is as it is drawn. */
    private static final double DRAWN = 188;

    private final Proportions proportions = Proportions.MODEL;
    private final V3 sits = new V3(0, SIT_DOWN, SIT_BACK);
    private final Vec3 seat;
    private final double scale;

    /** A figure {@code tall} cm tall, sitting at {@code seat} in the world. */
    public Seating(final Vec3 seat, final double tall) {
        this.seat = seat;
        this.scale = tall / DRAWN;
    }

    /** {@code pose}, hanging free from its pelvis, the pelvis put so that where it sits is at nought. */
    public Rig rig(final Pose pose) {
        final V3 at = new Rig(proportions, pose.rooted(V3.ZERO), false).place(Part.PELVIS, sits);
        return new Rig(proportions, pose.rooted(at.times(-1)), false);
    }

    /** {@code world}, a place in the world, in the figure's own frame. */
    public V3 own(final Vec3 world) {
        final Vec3 d = world.minus(seat).times(1 / scale);
        return new V3(-d.z(), d.y(), d.x());
    }

    /** How far {@code own} centimetres of the figure's are in the world. */
    public double world(final double own) {
        return own * scale;
    }

    /** What puts a point of the figure, in its own frame, where it is in the world. */
    public Mat4 placed() {
        final Mat4 turned = new Mat4(new Vec3(0, 0, scale), new Vec3(0, scale, 0), new Vec3(-scale, 0, 0));
        return new Mat4(seat).times(turned);
    }
}
