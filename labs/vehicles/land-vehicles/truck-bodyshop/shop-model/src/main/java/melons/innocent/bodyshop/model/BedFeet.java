package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.BedHolds;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The brackets on a cargo bed's sills, made, that it is bolted down to its truck's frame by, and where that holds it.
 *
 * @param bed its figures
 */
record BedFeet(CargoBed bed) {

    private static final int ROUND = 24;
    /** How much wider the hole is than the bolt, all round, and how far the ribs reach out at their tops. */
    private static final double LOOSE = 0.05;
    private static final double TOP = 2;
    /** How far off the rails' sides the frame's plates are, and so off the sills'. */
    private static final double CLEAR = 0.02;
    /** How high they are at the ledge's edge. */
    private static final double EDGE = 2;

    List<Piece> pieces() {
        return IntStream.range(0, bed.holds().feet().size()).mapToObj(k -> new Piece(bed.holds().foot(k),
                new BedParts.BedFoot(), true, Material.STEEL, form(bed.holds().feet().get(k).along()))).toList();
    }

    List<Joint> joints() {
        return IntStream.range(0, bed.holds().feet().size()).mapToObj(k -> new Joint(BedDeck.SILL,
                bed.holds().foot(k), new Vec3(bed.size().sills(), bed.holds().foot().top() / 2,
                bed.holds().feet().get(k).along()))).toList();
    }

    /** Over each bolt, under its bracket's ledge, and on each sill's side level with the top of the frame's plate. */
    List<Pieced.Held> held() {
        final BedHolds holds = bed.holds();
        final List<Pieced.Held> all = new ArrayList<>();
        for (int k = 0; k < holds.feet().size(); k++) {
            all.add(new Pieced.Held(holds.foot(k), holds.feet().get(k).name(), new Vec3(bed.size().sills()
                    + holds.foot().bolt(), holds.foot().low(), holds.feet().get(k).along())));
        }
        holds.welds().forEach(w -> all.add(new Pieced.Held(BedDeck.SILL, w.name(), new Vec3(bed.size().sills()
                + CLEAR, w.up(), w.along()))));
        return all;
    }

    private Mesh form(final double along) {
        final BedHolds.Foot is = bed.holds().foot();
        final double thick = bed.thick().of(new BedParts.BedFoot());
        final double out = bed.size().sills();
        final double near = out + thick;
        final double far = out + is.reach();
        final double over = is.low() + thick;
        final double half = is.wide() / 2;
        final List<Mesh> all = new ArrayList<>(List.of(
                new Blocks().box(out, near, is.low(), is.top(), along - half, along + half),
                new Plate(List.of(new Spot(near, -half), new Spot(far, -half), new Spot(far, half),
                        new Spot(near, half)), List.of(new Outlines(ROUND).circle(new Spot(out + is.bolt(), 0),
                        is.round() + LOOSE)), new Vec3(0, is.low() + thick / 2, along), new Vec3(1, 0, 0),
                        new Vec3(0, 0, 1), thick).mesh()));
        final List<Spot> rib = List.of(new Spot(near, over), new Spot(far, over), new Spot(far, over + EDGE),
                new Spot(near + TOP, is.top()), new Spot(near, is.top()));
        all.add(new Blocks().upright(rib, List.of(), along + half - thick, along + half));
        all.add(new Blocks().upright(rib, List.of(), along - half, along - half + thick));
        return new Blocks().joined(all);
    }
}
