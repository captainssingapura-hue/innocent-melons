package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * How the ends of two pipes are held together so that either may move a little: a short hose round both, and a clamp
 * round that at either end. If one end is wider than the other the hose widens between them.
 *
 * @param ends  how far round the first pipe's end is outside, and the second's
 * @param hose  how long the hose is, and how thick
 * @param gap   how far the pipes' ends are from each other
 * @param clamp a clamp: how wide, and how thick
 * @param round how many flat sides it is round in
 * @param group what they are among
 * @param soft  what the hose is made of
 * @param drawn what the clamps are
 */
public record HoseJoint(Spot ends, Spot hose, double gap, Spot clamp, int round, Group group, Made soft,
                        Made drawn) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double CLEAR = 0.03;

    /**
     * The hose, the first end at {@code at}, the second {@code way} from there. Its points: the two ends, "on" and
     * "next"; and where its clamps go, "clamp 1" and "clamp 2".
     */
    public Part hose(final String name, final Vec3 at, final Vec3 way) {
        final Vec3 off = way.times(hose.u() / 2 - clamp.u());
        final Vec3 middle = at.plus(way.times(gap / 2));
        return new Part(name, group, false, List.of(new Point("on", at), new Point("next", at.plus(way.times(gap))),
                new Point("clamp 1", middle.minus(off)), new Point("clamp 2", middle.plus(off))), form(middle, way),
                soft).as(new AirAndFuel.ConnectingHose());
    }

    /** Its middle at {@code at}: straight, or if one end is wider, widening between the two. */
    private Mesh form(final Vec3 at, final Vec3 way) {
        if (ends.u() == ends.v()) {
            return ring(at, way, hose.u(), ends.u() + CLEAR, hose.v());
        }
        final double first = ends.u() + CLEAR + hose.v();
        final double second = ends.v() + CLEAR + hose.v();
        return new BentPipe(new Course(List.of(at.minus(way.times(hose.u() / 2)), at.minus(way.times(gap / 2)),
                at.plus(way.times(gap / 2)), at.plus(way.times(hose.u() / 2))), 1),
                List.of(first, first, second, second), hose.v(), round).mesh();
    }

    /** The clamp round a hose at its {@code which} end, 1 or 2, at {@code at}. Its point: "on". */
    public Part clamp(final String name, final int which, final Vec3 at, final Vec3 way) {
        final double under = (which == 1 ? ends.u() : ends.v()) + hose.v() + 2 * CLEAR;
        final double over = under + clamp.v() + CLEAR;
        final Vec3 top = Math.abs(way.y()) > 0.7 ? AHEAD : UP;
        final Vec3 across = way.cross(top).times(clamp.u());
        final Vec3 screw = at.plus(top.times(over + clamp.u() * 0.3));
        final Shapes shapes = new Shapes(round);
        return new Part(name, group, false, List.of(new Point("on", at)), shapes.joined(List.of(
                ring(at, way, clamp.u(), under, clamp.v()),
                shapes.drum(screw.minus(across), screw.plus(across), clamp.u() * 0.35))), drawn)
                .as(new AirAndFuel.HoseClamp());
    }

    /** A ring {@code thick} thick round what is {@code inner} round. */
    private Mesh ring(final Vec3 at, final Vec3 way, final double wide, final double inner, final double thick) {
        return new Sleeve(at, way, wide, inner + thick, inner, round).mesh();
    }
}
