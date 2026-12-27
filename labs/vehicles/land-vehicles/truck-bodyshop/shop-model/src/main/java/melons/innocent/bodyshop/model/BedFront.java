package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.BedHead;
import melons.innocent.bodyshop.spec.BoxSection;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.Cut;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A cargo bed's headboard, made: its posts, the inner ones from the sills' undersides up and the outer ones from the
 * side rails', the bar along their tops, and the sheet behind them with its slots.
 *
 * @param bed its figures
 */
record BedFront(CargoBed bed) {

    static final String INNER = "inner headboard post";
    static final String OUTER = "outer headboard post";
    static final String TOP = "headboard top";
    static final String SHEET = "headboard sheet";
    private static final int ROUND = 16;
    private static final double GAP = 0.02;

    List<Piece> pieces() {
        final BedHead of = bed.head();
        final double ahead = of.top().deep() / 2;
        final double up = high() - of.top().wide() / 2;
        final Place end = new Place(of.half(), up, ahead);
        return List.of(post(INNER, of.inner(), bed.sillsUp()), post(OUTER, of.outer(), bed.edgeUp()),
                new Piece(TOP, new BedParts.HeadboardTop(), false, Material.STEEL, hollow(TOP,
                        new BedParts.HeadboardTop(), of.top(), new Place(0, 1, 0), end.mirrored(), end)),
                new Piece(SHEET, new BedParts.HeadboardSheet(), false, Material.STEEL, sheet()));
    }

    List<Joint> joints() {
        final BedHead of = bed.head();
        final double middle = bed.floorUp() + of.high() / 2;
        final double tops = high() - of.top().wide();
        final double ahead = of.top().deep() / 2;
        return List.of(new Joint(BedDeck.SILL, INNER, new Vec3(of.inner(), bed.crossUp(), 0)),
                new Joint(BedDeck.FRONT, INNER, new Vec3(of.inner(), bed.deckUp(), 0)),
                new Joint(BedDeck.SIDE, OUTER, new Vec3(of.outer(), bed.edgeUp(), 0)),
                new Joint(BedDeck.FRONT, OUTER, new Vec3(of.outer(), bed.deckUp(), 0)),
                new Joint(INNER, TOP, new Vec3(of.inner(), tops, ahead)),
                new Joint(OUTER, TOP, new Vec3(of.outer(), tops, ahead)),
                new Joint(INNER, SHEET, new Vec3(of.inner(), middle, 0)),
                new Joint(OUTER, SHEET, new Vec3(of.outer(), middle, 0)),
                new Joint(TOP, SHEET, new Vec3(0, high() - of.top().wide() / 2, 0)));
    }

    /** How high its top is. */
    private double high() {
        return bed.floorUp() + bed.head().high();
    }

    private Piece post(final String name, final double out, final double low) {
        final BoxSection of = bed.head().post();
        final double ahead = of.deep() / 2;
        return new Piece(name, new BedParts.HeadboardPost(), true, Material.STEEL, hollow(name,
                new BedParts.HeadboardPost(), of, new Place(1, 0, 0), new Place(out, low, ahead),
                new Place(out, high() - bed.head().top().wide(), ahead)));
    }

    private Mesh hollow(final String name, final Leaf<?> kind, final BoxSection of, final Place facing,
                        final Place from, final Place to) {
        final Place way = to.minus(from);
        return new HollowBar(new CellBar(name, kind, false, List.of(from, to), of, facing, new Cut(from, way),
                new Cut(to, way)), bed.thick().of(kind)).mesh();
    }

    private Mesh sheet() {
        final double half = bed.head().half();
        final double low = bed.floorUp() + GAP;
        return new Blocks().upright(List.of(new Spot(-half, low), new Spot(half, low), new Spot(half, high()),
                new Spot(-half, high())), slots(), -bed.thick().of(new BedParts.HeadboardSheet()), 0);
    }

    /** In rows, one slot between each two posts. */
    private List<List<Spot>> slots() {
        final BedHead of = bed.head();
        final BedHead.Windows in = of.windows();
        final double off = of.post().wide() / 2 + in.clear();
        final double middle = 2 * (of.inner() - off);
        final double side = of.outer() - of.inner() - 2 * off;
        final List<List<Spot>> all = new ArrayList<>();
        for (int k = 0; k < in.rows(); k++) {
            final double up = bed.floorUp() + in.low() + k * in.apart();
            all.add(new Outlines(ROUND).slot(new Spot(0, up), middle, in.slot()));
            all.add(new Outlines(ROUND).slot(new Spot((of.inner() + of.outer()) / 2, up), side, in.slot()));
            all.add(new Outlines(ROUND).slot(new Spot(-(of.inner() + of.outer()) / 2, up), side, in.slot()));
        }
        return all;
    }
}
