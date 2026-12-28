package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.BodyMounts;
import melons.innocent.frame.truck.spec.LedgeBracket;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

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
    private static final double GAP = 0.02;

    /** One of the brackets. */
    public Part bracket(final LedgeBracket is) {
        return new Part(is.name(), Group.FRAME, true, List.of(rail(is.along()), new Point(BODY,
                ledge(is).held())),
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
    List<Mesh> meshes(final LedgeBracket is) {
        return ledge(is).meshes();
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

    private Ledge ledge(final LedgeBracket is) {
        return new Ledge(frame, is, frame.thick().of(new FrameParts.BodyBracket()));
    }

    private Point rail(final double along) {
        return new Point(RAIL, new Vec3(web(along), frame.middle(), along));
    }

    private double web(final double along) {
        return frame.across().at(along).far();
    }
}
