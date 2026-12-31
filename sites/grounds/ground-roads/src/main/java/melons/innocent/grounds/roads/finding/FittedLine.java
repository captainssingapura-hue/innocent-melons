package melons.innocent.grounds.roads.finding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

/**
 * Proposes where a path lies that a map has a line of, to be written down. A map's line is some metres off, and on a
 * steep slope a few metres aside are as many up or down: so the line is moved a little to either side of where the map
 * has it, wherever the path then climbs more gently and lies more nearly level across, and lies nowhere lower than is
 * said. The best of all such lines is found, gone along from the first place to the last. It is a proposal; the
 * specification is what is written, and nobody asks this again.
 *
 * @param land   the land as it lies
 * @param reach  how far aside of the map's line it may lie, in centimetres
 * @param lowest how low it may lie, in the land's own heights, in centimetres: over a lake's water, say
 * @param gentle how steep it may climb and still be called gentle, up for a way along
 */
public record FittedLine(Relief land, double reach, double lowest, double gentle) {

    private static final double METRE = 100;
    /** How far apart its places are along it at the most, and those it may take at each, in centimetres. */
    private static final double ALONG = 400;
    private static final double ASIDE = 50;
    /** How many of those it may go aside from one place to the next, and how many places on it is seen how it heads. */
    private static final int SWAY = 6;
    private static final int HEADED = 3;
    /** And over how many each way it is seen how it bends: where it bends much, it stays where the map has it. */
    private static final int SEEN = 5;
    /** How far to either side of it the land is looked at, in centimetres. */
    private static final double BESIDE = 250;
    /**
     * What it costs to be off the map's line, and the more so in a bend; to fall across, to go aside, to climb and to
     * climb steeply.
     */
    private static final double OFF = 0.02;
    private static final double BENT = 20;
    private static final double ACROSS = 2;
    private static final double SWAYED = 2;
    private static final double LONG = 0.05;
    private static final double CLIMBED = 30;
    private static final double STEEP = 400;

    /** The places it may take beside one of the line's, and what each costs by itself. */
    private record Beside(List<Spot> spots, double[] costs) {
    }

    /** It along {@code line}, that ends where it begins if {@code closed}: a place every few metres, on the land. */
    public List<Spot> along(final List<Spot> line, final boolean closed) {
        final List<Spot> places = evenly(line);
        final int each = (int) Math.round(reach / ASIDE);
        final List<Beside> all = new ArrayList<>();
        for (int k = 0; k < places.size(); k++) {
            all.add(beside(places.get(k), aside(places, k, closed), each, OFF + BENT * bent(places, k, closed)));
        }
        return best(all, each);
    }

    /** The line's own points, and as many evenly between each two that none are further apart than is said. */
    private List<Spot> evenly(final List<Spot> line) {
        final List<Spot> places = new ArrayList<>(List.of(line.getFirst()));
        for (int k = 1; k < line.size(); k++) {
            final Spot from = line.get(k - 1);
            final Spot way = line.get(k).minus(from);
            final int many = (int) Math.max(1, Math.ceil(way.length() / ALONG));
            for (int one = 1; one <= many; one++) {
                places.add(from.plus(way.times((double) one / many)));
            }
        }
        return places;
    }

    /** Straight to the right of how the line heads there, one long. */
    private Spot aside(final List<Spot> places, final int k, final boolean closed) {
        final Spot way = near(places, k + HEADED, closed).minus(near(places, k - HEADED, closed)).unit();
        return new Spot(way.along(), 0, -way.across());
    }

    /** How much of its way there it loses by its bends: nothing where it is straight, and all of it round a hairpin. */
    private double bent(final List<Spot> places, final int k, final boolean closed) {
        double gone = 0;
        for (int one = k - SEEN; one < k + SEEN; one++) {
            gone += near(places, one + 1, closed).minus(near(places, one, closed)).length();
        }
        return gone == 0 ? 0 : 1 - near(places, k + SEEN, closed).minus(near(places, k - SEEN, closed)).length() / gone;
    }

    private Spot near(final List<Spot> places, final int k, final boolean closed) {
        final int many = places.size();
        return places.get(closed ? Math.floorMod(k, many) : Math.clamp(k, 0, many - 1));
    }

    private Beside beside(final Spot place, final Spot aside, final int each,
                          final double held) {
        final List<Spot> spots = new ArrayList<>();
        final double[] costs = new double[2 * each + 1];
        for (int k = 0; k < costs.length; k++) {
            final double off = (k - each) * ASIDE;
            final Spot spot = place.plus(aside.times(off));
            // the steeper of its two sides, so that it keeps off the foot of a cliff as off the edge of one
            final double falls = Math.max(Math.abs(high(spot.plus(aside.times(BESIDE))) - high(spot)), Math.abs(high(
                    spot.minus(aside.times(BESIDE))) - high(spot))) / BESIDE;
            spots.add(new Spot(spot.across(), Math.max(high(spot), lowest), spot.along()));
            costs[k] = ACROSS * falls * falls + held * off * off / METRE / METRE;
        }
        return new Beside(spots, costs);
    }

    private double high(final Spot spot) {
        return land.natural(spot.across(), spot.along());
    }

    /** The cheapest way along them all, that begins on the map's line. */
    private List<Spot> best(final List<Beside> all, final int each) {
        final int wide = 2 * each + 1;
        final int[][] from = new int[all.size()][wide];
        double[] costs = new double[wide];
        Arrays.fill(costs, Double.POSITIVE_INFINITY);
        costs[each] = 0;
        for (int k = 1; k < all.size(); k++) {
            final double[] next = new double[wide];
            for (int to = 0; to < wide; to++) {
                next[to] = Double.POSITIVE_INFINITY;
                for (int one = Math.max(0, to - SWAY); one <= Math.min(wide - 1, to + SWAY); one++) {
                    final double cost = costs[one] + gone(all.get(k - 1).spots().get(one), all.get(k).spots().get(to),
                            (to - one) * ASIDE / METRE);
                    if (cost < next[to]) {
                        next[to] = cost;
                        from[k][to] = one;
                    }
                }
                next[to] += all.get(k).costs()[to];
            }
            costs = next;
        }
        final List<Spot> best = new ArrayList<>();
        int at = each;
        for (int k = all.size() - 1; k >= 0; k--) {
            best.add(all.get(k).spots().get(at));
            at = from[k][at];
        }
        Collections.reverse(best);
        return best;
    }

    /** What it costs to go from one place to another, so far aside of how the line goes, in metres. */
    private double gone(final Spot one, final Spot other, final double swayed) {
        final double far = Math.max(Math.hypot(other.across() - one.across(), other.along() - one.along()), ASIDE);
        final double climbs = Math.abs(other.up() - one.up()) / far;
        final double over = Math.max(0, climbs - gentle);
        return CLIMBED * climbs * climbs + STEEP * over * over + SWAYED * swayed * swayed + LONG * far / METRE;
    }
}
