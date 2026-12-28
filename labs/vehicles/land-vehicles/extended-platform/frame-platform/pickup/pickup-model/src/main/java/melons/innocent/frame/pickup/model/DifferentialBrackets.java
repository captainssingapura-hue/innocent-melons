package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.MountEye;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Clevis;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * What a front differential is hung from: a bracket for each of its eyes, two cheeks and a back welded to the engine's
 * crossmember, ahead of it or behind, with a bolt across. Said together, as one part; its own frame is at the middle of
 * the crossmember's front. Its points: that, and the middle of each bolt.
 *
 * @param frame the frame it is of
 */
public record DifferentialBrackets(PickupFrame frame) {

    /** What it is called, and its point on the crossmember. */
    public static final String NAME = "front differential brackets";
    static final String MEMBER = "crossmember";
    private static final int ROUND = 24;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** How far apart its cheeks are, how wide, how far round the bolt; the bolt; what is left for the welds. */
    private static final double BETWEEN = 4.6;
    private static final double WIDE = 4.4;
    private static final double TIP = 1.9;
    private static final double BOLT = 0.7;
    private static final double GAP = 0.05;

    /** It. */
    public Part part() {
        final List<Point> points = new ArrayList<>(List.of(new Point(MEMBER, new Vec3(0, 0, 0))));
        final List<Mesh> made = new ArrayList<>();
        final Shapes shapes = new Shapes(ROUND);
        for (final MountEye eye : frame.differentialEyes()) {
            final Vec3 bolt = new Vec3(eye.out(), eye.up(), eye.along()).minus(at());
            points.add(new Point(eye.name(), bolt));
            made.add(new Clevis(bolt, new Vec3(bolt.x(), bolt.y(), face(eye)), ACROSS,
                    BETWEEN, thick(), TIP, BOLT, WIDE, ROUND).mesh());
            final Vec3 half = ACROSS.times(BETWEEN / 2 + thick() + 0.6);
            made.add(shapes.drum(bolt.minus(half), bolt.plus(half), BOLT));
        }
        return new Part(NAME, Group.FRAME, false, points, shapes.joined(made), new Made(Material.STEEL, false))
                .as(new FrameParts.DifferentialBracket());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        final Crossbar bar = new Crossbar(frame, member());
        return bar.at().plus(bar.part().point(Crossbar.FRONT).at());
    }

    /** The crossmember it is on. */
    Crossmember member() {
        return frame.frontCrossmembers().stream().filter(c -> c.kind() instanceof FrameParts.EngineCrossmember)
                .findFirst().orElseThrow();
    }

    /** Where the back of {@code eye}'s bracket is, from its own frame: just off the crossmember's front or its rear. */
    private double face(final MountEye eye) {
        return eye.along() > member().along() ? GAP : -member().wide() - GAP;
    }

    private double thick() {
        return frame.thick().of(new FrameParts.DifferentialBracket());
    }
}
