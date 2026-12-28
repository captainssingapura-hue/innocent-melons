package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.BodyMount;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * An arm out from the rail that a body stands on, one each side, said as the right one: a shelf with a hole for the
 * bolt, and a cheek under each edge of it, deepest at the rail. Its own frame is where it meets the rail, halfway up.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record CabArm(PickupFrame frame, BodyMount is) {

    /** Its point on top, over its bolt. */
    public static final String TOP = "top";
    private static final double GAP = 0.05;
    /** How far past the bolt it reaches, and how deep its cheeks are there. */
    private static final double PAST = 4;
    private static final double SHALLOW = 1.5;

    /** It. */
    Part part() {
        final double thick = frame.thick().of(new FrameParts.CabMount());
        final double rail = frame.across().at(is.along()).far();
        final Vec3 at = new Vec3(rail, frame.upright().at(is.along()).middle(), is.along());
        final double reach = is.out() + PAST - rail - GAP;
        final Vec3 across = new Vec3(1, 0, 0);
        final Vec3 up = new Vec3(0, 1, 0);
        final Vec3 ahead = new Vec3(0, 0, 1);
        final Vec3 top = new Vec3(rail + GAP, is.up() - thick / 2, is.along());
        final List<Mesh> made = new ArrayList<>(List.of(new Plate(
                List.of(new Spot(0, -is.wide() / 2), new Spot(reach, -is.wide() / 2), new Spot(reach, is.wide() / 2),
                        new Spot(0, is.wide() / 2)), List.of(new Outlines(24).circle(new Spot(is.out() - rail - GAP, 0),
                        is.bolt() / 2)), top.minus(at), across, ahead, thick).mesh()));
        for (final int side : List.of(1, -1)) {
            final Vec3 cheek = new Vec3(rail + GAP, is.up() - thick, is.along() + side * (is.wide() - thick) / 2);
            made.add(new Plate(List.of(new Spot(0, 0), new Spot(0, thick - is.deep()), new Spot(reach, -SHALLOW),
                    new Spot(reach, 0)), List.of(), cheek.minus(at), across, up, thick).mesh());
        }
        return new Part(is.name(), Group.FRAME, true, List.of(new Point(Clevis.RAIL, new Vec3(0, 0, 0)),
                new Point(TOP, new Vec3(is.out(), is.up(), is.along()).minus(at))), new Shapes(24).joined(made),
                new Made(Material.STEEL, false)).as(new FrameParts.CabMount());
    }
}
