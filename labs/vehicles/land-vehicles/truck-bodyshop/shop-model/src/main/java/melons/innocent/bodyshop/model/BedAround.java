package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.BedEdging;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * What is round the outside of a cargo bed's deck, made: its pockets, each a box open at its top with a gap in its foot
 * for the wet to run out by, and the bands outside them.
 *
 * @param bed its figures
 */
record BedAround(CargoBed bed) {

    static final String SIDE_POCKET = "bed side pocket ";
    static final String TAIL_POCKET = "bed tail pocket ";
    static final String SIDE_BAND = "bed side rub rail";
    static final String TAIL_BAND = "bed tail rub rail";
    /** How wide the gap in a pocket's foot is. */
    private static final double DRAIN = 0.8;

    /**
     * A pocket.
     *
     * @param name  what it is called
     * @param edge  the edge it is on
     * @param along where its middle is along that
     */
    record Pocket(String name, BedEdge edge, double along) {
    }

    /** Those along the right side, from the front. */
    List<Pocket> sides() {
        final BedEdge edge = new BedEdge(false, bed.size().half());
        final List<Pocket> all = new ArrayList<>();
        bed.size().pocketed().forEach(k -> all.add(new Pocket(SIDE_POCKET + (all.size() + 1), edge,
                bed.size().along(k))));
        return all;
    }

    /** Those behind on the right, from the middle. */
    List<Pocket> tails() {
        final BedEdge edge = new BedEdge(true, -bed.size().length());
        final List<Pocket> all = new ArrayList<>();
        bed.edging().tail().forEach(out -> all.add(new Pocket(TAIL_POCKET + (all.size() + 1), edge, out)));
        return all;
    }

    /** How high a post stands in one, on its foot. */
    double foot() {
        return low() + wall();
    }

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>();
        sides().forEach(p -> all.add(pocket(p)));
        tails().forEach(p -> all.add(pocket(p)));
        final double in = bed.edging().deep();
        final double out = in + thick();
        final double half = bed.size().half();
        final double back = -bed.size().length();
        final double high = bed.deckUp() - bed.edging().under();
        final double under = high - bed.edging().band();
        all.add(new Piece(SIDE_BAND, new BedParts.RubRail(), true, Material.STEEL, new Blocks().box(half + in,
                half + out, under, high, back - out, 0)));
        all.add(new Piece(TAIL_BAND, new BedParts.RubRail(), false, Material.STEEL, new Blocks().box(-half - in,
                half + in, under, high, back - out, back - in)));
        return all;
    }

    List<Joint> joints() {
        final double up = bed.deckUp() - bed.edging().under() - bed.edging().band() / 2;
        final double deep = bed.edging().deep();
        final List<Joint> all = new ArrayList<>();
        for (final Pocket p : sides()) {
            all.add(new Joint(BedDeck.SIDE, p.name(), p.edge().at(0, up, p.along())));
            all.add(new Joint(p.name(), SIDE_BAND, p.edge().at(deep, up, p.along())));
        }
        for (final Pocket p : tails()) {
            all.add(new Joint(BedDeck.REAR, p.name(), p.edge().at(0, up, p.along())));
            all.add(new Joint(p.name(), TAIL_BAND, p.edge().at(deep, up, p.along())));
        }
        all.add(new Joint(SIDE_BAND, TAIL_BAND, new Vec3(bed.size().half() + deep, up, -bed.size().length()
                - deep - thick() / 2)));
        return all;
    }

    private Piece pocket(final Pocket is) {
        final BedEdging of = bed.edging();
        final double wall = wall();
        final double from = is.along() - of.wide() / 2;
        final double to = is.along() + of.wide() / 2;
        final double high = bed.deckUp();
        final Mesh form = new Blocks().joined(List.of(
                is.edge().box(0, of.deep(), low(), high, from, from + wall),
                is.edge().box(0, of.deep(), low(), high, to - wall, to),
                is.edge().box(of.deep() - wall, of.deep(), low(), high, from + wall, to - wall),
                is.edge().box(0, of.deep() - wall - DRAIN, low(), foot(), from + wall, to - wall)));
        return new Piece(is.name(), new BedParts.StakePocket(), true, Material.STEEL, form);
    }

    private double low() {
        return bed.edgeUp() + bed.edging().over();
    }

    private double wall() {
        return bed.thick().of(new BedParts.StakePocket());
    }

    private double thick() {
        return bed.thick().of(new BedParts.RubRail());
    }
}
