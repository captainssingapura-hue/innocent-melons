package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.road.sections.Section;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds a groundwork for a section of road on a land, to be written down: its bed under the pavement with a verge all
 * round, and its sides just as far out as they need to go to meet the land. What it finds is a proposal; the
 * specification is what is written, and nobody asks this again.
 *
 * @param section the section
 * @param land    the land as it lies
 * @param datum   how high over the sea the land's height of nothing is, in centimetres
 */
public record Bedding(Section section, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far its bed goes beyond the pavement, every way, in centimetres. */
    private static final double VERGE = 50;
    /** How steep its sides are: dug in, as much up as out; banked up, two down for three out. */
    private static final double DUG = 1;
    private static final double BANKED = 2.0 / 3;
    /** How far past the land its sides go, so that they surely meet it, in centimetres; and how far is too far. */
    private static final double PAST = 30;
    private static final double STEP = 0.5;
    private static final double FURTHEST = 40;

    public Bed found() {
        final Edges edges = new Edges(section);
        final double proud = new Pavement().proud();
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int k = 0; k < edges.left().size(); k++) {
            final Spot one = edges.left().get(k).plus(edges.begins()).minus(new Spot(0, proud, 0));
            final Spot other = edges.right().get(k).plus(edges.begins()).minus(new Spot(0, proud, 0));
            left.add(on(other, one));
            right.add(on(one, other));
        }
        for (final List<Spot> side : List.of(left, right)) {
            side.addFirst(on(side.get(1), side.getFirst()));
            side.addLast(on(side.get(side.size() - 2), side.getLast()));
        }
        final List<Bed.Cross> crosses = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            crosses.add(new Bed.Cross(told(left.get(k)), told(right.get(k))));
        }
        final Bed.Side dug = side(crosses, DUG, 1);
        final Bed.Side banked = side(crosses, BANKED, -1);
        final double lowest = formed(crosses, -BANKED, banked.out()).edge().stream().mapToDouble(Spot::up).min()
                .orElseThrow();
        return new Bed(section.name(), crosses, dug, banked, Math.floor(lowest / METRE) - 1);
    }

    /** A verge's width beyond {@code to}, going on from {@code from} as that goes. */
    private Spot on(final Spot from, final Spot to) {
        final Spot way = to.minus(from);
        return to.plus(way.times(VERGE / Math.hypot(way.across(), way.along())));
    }

    private Bed.Place told(final Spot spot) {
        return new Bed.Place(thousandth(spot.across() / METRE), thousandth(spot.along() / METRE), thousandth(spot.up()
                / METRE));
    }

    private double thousandth(final double metres) {
        return Math.rint(metres * 1_000) / 1_000;
    }

    private Formed formed(final List<Bed.Cross> crosses, final double rise, final double out) {
        return new Formed(crosses.stream().map(cross -> cross.left().spot()).toList(), crosses.stream().map(cross ->
                cross.right().spot()).toList(), rise, out * METRE);
    }

    /** How its sides go, up or down as {@code way} says: as far out as they come past the land all round. */
    private Bed.Side side(final List<Bed.Cross> crosses, final double steep, final int way) {
        for (double out = STEP; out <= FURTHEST; out += STEP) {
            if (new Rim(land, datum).over(formed(crosses, way * steep, out)).stream().allMatch(over -> way * over
                    >= PAST)) {
                return new Bed.Side(thousandth(steep), out);
            }
        }
        throw new IllegalStateException("no side of the groundwork of " + section.name() + " meets the land within "
                + FURTHEST + " m");
    }
}
