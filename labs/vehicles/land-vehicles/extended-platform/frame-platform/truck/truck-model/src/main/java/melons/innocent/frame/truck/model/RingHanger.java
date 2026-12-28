package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.truck.spec.HungRing;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;

/**
 * What holds a truck's tailpipe, or one of its air tanks, under a rail as it is made ({@link HungRing}). Its own frame
 * is over the front axle, down the frame's middle, on the ground. Its points: where it is on the rail, and the middle
 * of what it holds, "held".
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record RingHanger(TruckFrame frame, HungRing is) {

    /** The points it is held by, on the right and as the other rail has it, and carries by. */
    static final String RAIL = "rail";
    public static final String HELD = "held";
    private static final int ROUND = 48;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.02;
    private static final double EDGE = 3;
    /** How long the ring is. */
    private static final double RING = 4;

    /** It. */
    public Part part() {
        final Vec3 rail = new Vec3(web(), frame.middle(), is.along());
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(RAIL + ", right", rail),
                new Point(RAIL + ", left", new Vec3(-rail.x(), rail.y(), rail.z())),
                new Point(HELD, new Vec3(is.side() * is.at().out(), is.at().up(), is.along()))),
                new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(is.kind());
    }

    /** Its plate, the ring, what joins the two and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double thick = frame.thick().of(is.kind());
        final double low = is.top() - is.foot().down();
        final double near = web() + GAP;
        final double reach = is.at().out() + is.round() + GAP + thick / 2;
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(new Vec3(is.side() * (near + thick / 2), (low + is.top()) / 2, is.along()), thick,
                        is.top() - low, is.foot().length()),
                new Sleeve(new Vec3(is.side() * is.at().out(), is.at().up(), is.along()), AHEAD, RING,
                        is.round() + GAP + thick, is.round() + GAP, ROUND).mesh(),
                shapes.box(new Vec3(is.side() * (reach + near + thick / 2) / 2, is.at().up(), is.along()),
                        near + thick / 2 - reach, thick, RING)));
        for (final double up : List.of(is.top() - EDGE, is.top() - 4 * EDGE)) {
            all.add(new BoltHead().on(new Vec3(is.side() * (near + thick), up, is.along()), OUT.times(is.side())));
        }
        return all;
    }

    private double web() {
        return frame.across().at(is.along()).far();
    }
}
