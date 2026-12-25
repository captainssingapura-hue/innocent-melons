package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.BodyMounts;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a rigid truck's body is held to its rails by as it is made ({@link BodyMounts}), said as the right ones: the
 * brackets it can shift on and the plates it cannot. Their own frame is over the front axle, down the frame's middle,
 * on the ground. Their points: where each is on the rail, and where the body is held, "body": over the hole in a
 * bracket's ledge, or on a plate's inner side level with its top.
 *
 * @param frame the frame they are of
 */
public record BodyHolder(TruckFrame frame) {

    public static final String BODY = "body";
    static final String RAIL = "rail";
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double GAP = 0.02;
    /** How far a bracket's ribs reach out at its foot, and how deep they are at their ends. */
    private static final double FOOT = 2;
    private static final double DEEP = 6;
    /** How far over its foot a bracket's lower bolt is, and the other over that. */
    private static final double LOWER = 3.5;
    private static final double APART = 6;

    /** One of the brackets. */
    public Part bracket(final BodyMounts.Bracket is) {
        return new Part(is.name(), Group.FRAME, true, List.of(rail(is.along()), new Point(BODY,
                new Vec3(web(is.along()) + is.bolt(), is.top(), is.along()))),
                new Shapes(ROUND).joined(meshes(is)), new Made(Material.STEEL, false))
                .as(new FrameParts.BodyBracket());
    }

    /** One of the plates. */
    public Part plate(final BodyMounts.Fixing is) {
        return new Part(is.name(), Group.FRAME, true, List.of(rail(is.along()), new Point(BODY,
                new Vec3(web(is.along()) + GAP, is.top(), is.along()))),
                new Shapes(ROUND).joined(meshes(is)), new Made(Material.STEEL, false)).as(new FrameParts.BodyPlate());
    }

    /** A bracket's plate, its ledge, its ribs and its bolts' heads, each a closed form. */
    List<Mesh> meshes(final BodyMounts.Bracket is) {
        final double thick = frame.thick().of(new FrameParts.BodyBracket());
        final double web = web(is.along());
        final double near = web + GAP + thick;
        final double far = web + is.reach();
        final double half = is.wide() / 2 - thick;
        final List<Mesh> all = new ArrayList<>(List.of(
                new Shapes(ROUND).box(new Vec3(near - thick / 2, (is.low() + is.top()) / 2, is.along()), thick,
                        is.top() - is.low(), is.wide()),
                new Plate(List.of(new Spot(near, -half), new Spot(far, -half), new Spot(far, half),
                        new Spot(near, half)), List.of(new Outlines(ROUND).circle(new Spot(web + is.bolt(), 0),
                        is.round())), new Vec3(0, is.top() - thick / 2, is.along()), OUT, AHEAD, thick).mesh()));
        for (final int end : List.of(1, -1)) {
            all.add(new Plate(List.of(new Spot(near, is.low()), new Spot(near + FOOT, is.low()),
                    new Spot(far, is.top() - DEEP), new Spot(far, is.top()), new Spot(near, is.top())), List.of(),
                    new Vec3(0, 0, is.along() + end * (half + thick / 2)), OUT, UP, thick).mesh());
        }
        for (final double up : List.of(LOWER, LOWER + APART)) {
            all.add(new BoltHead().on(new Vec3(near, is.low() + up, is.along()), OUT));
        }
        return all;
    }

    /** A plate and its bolts' heads. */
    List<Mesh> meshes(final BodyMounts.Fixing is) {
        final double thick = frame.thick().of(new FrameParts.BodyPlate());
        final double face = web(is.along()) + GAP + thick;
        final List<Mesh> all = new ArrayList<>(List.of(new Shapes(ROUND).box(new Vec3(face - thick / 2,
                (is.low() + is.top()) / 2, is.along()), thick, is.top() - is.low(), is.wide())));
        for (final int k : List.of(1, 0, -1)) {
            all.add(new BoltHead().on(new Vec3(face, is.bolts(), is.along() + k * is.apart()), OUT));
        }
        return all;
    }

    private Point rail(final double along) {
        return new Point(RAIL, new Vec3(web(along), frame.middle(), along));
    }

    private double web(final double along) {
        return frame.across().at(along).far();
    }
}
