package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.CouplingMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The angle along a truck's rail that its trailer coupling is bolted to ({@link CouplingMounts}), said as the right
 * one: one leg down the rail's web outside, the other out, flush with the rail's top. Its own frame is over the front
 * axle, down the frame's middle, on the ground. Its points: where it is on the rail, and the middle of its top.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record CouplingAngle(TruckFrame frame, CouplingMounts is) {

    static final String RAIL = "rail";
    public static final String TOP = "top";
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GAP = 0.02;
    /** How many bolts hold it to the web, and how far the end ones are from its ends. */
    private static final int BOLTS = 7;
    private static final double EDGE = 4;

    /** It. */
    public Part part() {
        return new Part(CouplingMounts.ANGLE, Group.FRAME, true, List.of(
                new Point(RAIL, new Vec3(web(), frame.middle(), is.along())), new Point(TOP, top())),
                new Shapes(8).joined(meshes()), new Made(Material.STEEL, false)).as(new FrameParts.CouplingAngle());
    }

    /** The middle of its upper leg's top. */
    Vec3 top() {
        return new Vec3(web() + GAP + is.leg() / 2, high(), is.along());
    }

    /** How high the rails' tops are, and its own. */
    double high() {
        return frame.ground() + frame.rail().high();
    }

    /** Its two legs, one closed form, and its bolts' heads. */
    List<Mesh> meshes() {
        final double thick = frame.thick().of(new FrameParts.CouplingAngle());
        final double near = web() + GAP;
        final double top = high();
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(List.of(new Spot(near, top - is.leg()),
                new Spot(near + thick, top - is.leg()), new Spot(near + thick, top - thick),
                new Spot(near + is.leg(), top - thick), new Spot(near + is.leg(), top), new Spot(near, top)),
                List.of(), new Vec3(0, 0, is.along()), RIGHT, UP, is.length()).mesh()));
        for (int k = 0; k < BOLTS; k++) {
            all.add(new BoltHead().on(new Vec3(near + thick, top - 0.68 * is.leg(), is.along()
                    + (is.length() - 2 * EDGE) * (k / (BOLTS - 1.0) - 0.5)), RIGHT));
        }
        return all;
    }

    private double web() {
        return frame.across().at(is.along()).far();
    }
}
