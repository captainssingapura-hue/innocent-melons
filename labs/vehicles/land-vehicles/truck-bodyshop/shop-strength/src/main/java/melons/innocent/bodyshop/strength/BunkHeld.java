package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.BunkLines;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Material;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What keeps a sleeper in a truck's bed, thrown against as hard as the law asks: the net pushed ahead at its middle,
 * its two straps stretching until they pull back as hard, and what they then do to the bars they end on. The
 * bars alone hold them: the floor's sheet, which helps, is left out.
 *
 * @param cell   the cell the bed is in
 * @param is     the bed
 * @param metal  what the cell is made of
 * @param joints how much of its strength the metal keeps by a joint
 */
public record BunkHeld(SafetyCell cell, BunkLines is, Material metal, double joints) {

    /** What the law asks straps to bear, both together, in newtons: 6,000 lb. */
    public static final double PUSH = 6_000 * 4.4482;
    /** How hard a strap is pulled to be longer by its own length, were it to go on so: a tenth longer at 11,120 N. */
    private static final double STRETCH = 11_120 / 0.10;
    private static final double FAR = 30;

    /** How hard each strap is pulled, in newtons. */
    public double pull() {
        return STRETCH * longer(thrown());
    }

    /** How far ahead the net goes at its middle, in centimetres. */
    public double thrown() {
        double low = 0;
        double high = 200;
        for (int k = 0; k < 60; k++) {
            final double middle = (low + high) / 2;
            final double ahead = STRETCH * longer(middle) * (ahead(middle, below()) + ahead(middle, above()));
            if (ahead < PUSH / 2) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** How many times harder than that the straps could pull on the roof's bow before the end of any bar gives. */
    public double roof() {
        return spare(bar(is.over()), is.hung(), new Place(0, -above(), thrown()));
    }

    /** And how many on the floor's crossmember. */
    public double floor() {
        final CellBar under = cell.bars().stream().filter(b -> !b.paired()
                && b.line().getFirst().up() < new CabInside(cell).floor()).min((a, b) -> Double.compare(off(a),
                off(b))).orElseThrow();
        return spare(under, under.line().getFirst().along(), new Place(0, below(), thrown()));
    }

    private double off(final CellBar bar) {
        return Math.abs(bar.line().getFirst().along() - is.strap().along());
    }

    private double spare(final CellBar bar, final double along, final Place way) {
        final Place right = new Place(is.strap().out(), height(bar), along);
        final Map<Place, String> also = new LinkedHashMap<>();
        also.put(right, bar.name());
        also.put(right.mirrored(), bar.name());
        final Skeleton skeleton = new Skeleton(cell, also);
        final Map<Integer, Double> at = new LinkedHashMap<>();
        also.keySet().forEach(place -> at.put(skeleton.nearest(bar.name(), place), 0.5));
        return new Push(skeleton, metal, joints, skeleton.held()).until(at, way.unit(), FAR).first() / (2 * pull());
    }

    /** How high the bar's middle line is over or under the strap. */
    private double height(final CellBar bar) {
        return bar.name().equals(is.over()) ? is.under(is.strap().out()) + bar.section().deep() / 2
                : bar.line().getFirst().up();
    }

    private CellBar bar(final String name) {
        return cell.bars().stream().filter(b -> b.name().equals(name)).findFirst().orElseThrow();
    }

    /** By what share of its length a strap is longer, its middle {@code thrown} so far. */
    private double longer(final double thrown) {
        return (Math.hypot(thrown, below()) + Math.hypot(thrown, above())) / (below() + above()) - 1;
    }

    private double ahead(final double thrown, final double run) {
        return thrown / Math.hypot(thrown, run);
    }

    /** How much of a strap is under the net's middle, and how much over it. */
    private double below() {
        return caught() - new CabInside(cell).floor() - is.strap().tab();
    }

    private double above() {
        return is.under(is.strap().out()) - is.strap().tab() - caught();
    }

    private double caught() {
        return is.net().rows().get(is.net().rows().size() / 2);
    }
}
