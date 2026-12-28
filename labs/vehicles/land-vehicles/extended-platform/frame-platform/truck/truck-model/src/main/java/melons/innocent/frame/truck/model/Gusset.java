package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.GussetSize;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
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
 * A plate that joins a truck's crossmember to a rail, over it or under it, said as the right one: flat on the
 * crossmember, drawing out toward the rail, and there bent back along the rail's web, bolted to both. Its own frame is
 * at the web's inner side, level with the face of the crossmember it lies on.
 *
 * @param frame the frame it is of
 * @param on    the crossmember it lies on
 * @param over  whether it is over that; else under it
 */
public record Gusset(TruckFrame frame, GussetedCrossmember on, boolean over) {

    /** Its own point, on the web, level with the crossmember's face. */
    static final String CORNER = "corner";
    private static final int ROUND = 24;
    /** How round its bend is inside; how far it is bent back along the web, at most; how much is left clear there. */
    private static final double BEND = 0.6;
    private static final double BACK = 7.5;
    private static final double CLEAR = 1;
    /** How far in from the web the nearest bolts through the crossmember are, and how far from one to the next. */
    private static final double NEAREST = 10.5;
    private static final double NEXT = 5.2;
    /** How far from its foot's ends the bolts through the web are, the ones within those, and down from its bend. */
    private static final double END = 2.6;
    private static final double WITHIN = 7.4;
    private static final double DOWN = 4;

    /** It. */
    public Part part() {
        return new Part(on.name() + "'s " + (over ? "upper" : "lower") + " gusset", Group.FRAME, true,
                List.of(new Point(CORNER, new Vec3(0, 0, 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.CrossmemberGusset());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>(List.of(sheet().mesh()));
        final GussetSize size = on.gussets();
        final int up = over ? 1 : -1;
        final BoltHead head = new BoltHead();
        for (final int ahead : List.of(1, -1)) {
            for (int k = 0; k < size.rows(); k++) {
                all.add(head.on(new Vec3(-NEAREST - k * NEXT, up * thick(), ahead * size.apart()),
                        new Vec3(0, up, 0)));
            }
            for (final double from : List.of(END, WITHIN)) {
                all.add(head.on(new Vec3(-thick(), -up * DOWN, ahead * (size.foot() / 2 - from)),
                        new Vec3(-1, 0, 0)));
            }
        }
        return all;
    }

    /** Its sheet alone, bent and cut out. */
    BentPlate sheet() {
        return new BentPlate(on.gussets(), thick(), BEND, Math.min(BACK, on.high() / 2 - CLEAR), over ? 1 : -1);
    }

    private double thick() {
        return frame.thick().of(new FrameParts.CrossmemberGusset());
    }
}
