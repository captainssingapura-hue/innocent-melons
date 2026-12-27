package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.EyeHanger;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What an end of a truck's leaf spring is hung by as it is made ({@link EyeHanger}). Its own frame is at the middle of
 * its bolt. Its points: that, and where it meets the rail's bottom. The bolt goes with what hangs on it.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record ShelfHanger(TruckFrame frame, EyeHanger is) {

    /** The point it is bolted to the rail at. */
    static final String RAIL = "rail";
    private static final int ROUND = 24;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    /** How far off the rail it is drawn; how far up its web what it is packed out with begins, over its bend. */
    private static final double GAP = 0.02;
    private static final double OVER = 2.6;
    /** How deep the web across ahead of one held by its shelf is. */
    private static final double DEEP = 9;
    /** How far in from its shelf's edge and from its ends its bolts are. */
    private static final double EDGE = 2.4;
    private static final int BOLTS = 4;

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point("bolt", new Vec3(0, 0, 0)),
                new Point(RAIL, new Vec3(0, frame.ground() - is.up(), 0))), new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(new FrameParts.SpringHanger());
    }

    /** It and its bolts' heads, each a closed form. */
    List<Mesh> meshes() {
        final double cheek = is.between() / 2 + thick();
        final double far = is.shelf() > 0 ? is.shelf() - is.out() : cheek;
        final List<Mesh> all = new ArrayList<>(List.of(cheek(1), cheek(-1), box(-cheek, far, top() - thick(), top(),
                -is.wide() / 2, is.wide() / 2)));
        all.addAll(is.shelf() > 0 ? onItsShelf(far) : besideTheRail());
        return all;
    }

    private Mesh cheek(final int side) {
        final Outlines outlines = new Outlines(ROUND);
        final double over = top() - thick() / 2;
        return new Plate(outlines.tab(is.wide(), over, is.round()), List.of(outlines.circle(new Spot(0, over),
                is.bolt())), new Vec3(side * (is.between() + thick()) / 2, over, 0), AHEAD, UP.times(-1), thick())
                .mesh();
    }

    /** A web across ahead of its bolt, and its bolts up through the shelf. */
    private List<Mesh> onItsShelf(final double far) {
        final double ahead = is.wide() / 2;
        final List<Mesh> all = new ArrayList<>(List.of(box(-is.between() / 2, is.between() / 2, top() - DEEP, top()
                - thick() / 2, ahead - thick(), ahead)));
        for (int k = 0; k < BOLTS; k++) {
            all.add(new BoltHead().on(new Vec3(far - EDGE, top() - thick(), -ahead + EDGE + (is.wide() - 2 * EDGE) * k
                    / (BOLTS - 1)), new Vec3(0, -1, 0)));
        }
        return all;
    }

    /** Its outer cheek on up beside the rail's web, ribs to it at either end, and its bolts through both. */
    private List<Mesh> besideTheRail() {
        final double in = frame.across().at(is.along()).far() + GAP - is.out();
        final double inner = is.between() / 2;
        final double high = top() + is.beside();
        final double half = is.wide() / 2;
        final List<Mesh> all = new ArrayList<>(List.of(
                box(inner, inner + thick(), top() - thick() / 2, high, -half, half),
                box(in, inner + thick() / 2, top() + OVER, high, half - 2 * EDGE, half),
                box(in, inner + thick() / 2, top() + OVER, high, -half, -half + 2 * EDGE)));
        for (final double up : List.of(OVER + EDGE, is.beside() - EDGE)) {
            for (final int ahead : List.of(1, -1)) {
                all.add(new BoltHead().on(new Vec3(inner + thick(), top() + up, ahead * (half - EDGE)),
                        new Vec3(1, 0, 0)));
            }
        }
        return all;
    }

    private Mesh box(final double in, final double out, final double low, final double high, final double back,
                     final double front) {
        return new Shapes(ROUND).box(new Vec3((in + out) / 2, (low + high) / 2, (back + front) / 2), out - in,
                high - low, front - back);
    }

    /** How far over the bolt its shelf's top is. */
    private double top() {
        return frame.ground() - GAP - is.up();
    }

    private double thick() {
        return frame.thick().of(new FrameParts.SpringHanger());
    }
}
