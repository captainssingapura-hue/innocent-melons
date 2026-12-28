package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.AirShelf;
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
 * What a truck's air spring pushes up on as it is made ({@link AirShelf}). Its own frame is under the rail, over the
 * spring's middle. Its points: that, and where the spring is bolted to it.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record ShelfPlate(TruckFrame frame, AirShelf is) {

    /** The points it is held by and carries by. */
    static final String RAIL = "rail";
    public static final String SPRING = "spring";
    private static final int ROUND = 24;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final double GAP = 0.02;
    /** How far from its edges its bolts are. */
    private static final double EDGE = 2.6;

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point(RAIL, new Vec3(0, 0, 0)),
                new Point(SPRING, new Vec3(0, -GAP - thick(), 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.SpringSeat());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final double web = frame.across().at(is.along()).far() - is.out() + GAP;
        final double far = web + thick();
        final List<Mesh> all = new ArrayList<>(List.of(
                shapes.box(new Vec3((far - is.in()) / 2, -GAP - thick() / 2, 0), far + is.in(), thick(), is.wide()),
                shapes.box(new Vec3(web + thick() / 2, (is.tall() - GAP) / 2, 0), thick(), is.tall() + GAP,
                        is.wide())));
        for (final double up : List.of(2 * EDGE, is.tall() - EDGE)) {
            for (final int ahead : List.of(1, -1)) {
                all.add(new BoltHead().on(new Vec3(far, up, ahead * (is.wide() / 2 - EDGE)), OUT));
            }
        }
        return all;
    }

    private double thick() {
        return frame.thick().of(new FrameParts.SpringSeat());
    }
}
