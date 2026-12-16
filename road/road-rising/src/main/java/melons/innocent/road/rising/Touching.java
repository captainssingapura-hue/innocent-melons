package melons.innocent.road.rising;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Roads that cross on the level, as streets do, or lie side by side so close that they share ground, as the two
 * carriageways of an expressway may where a map has them too near each other: each as high as the other there. Not
 * where one is said to pass over the other or is in a tunnel and the other not, nor where two side by side do no more
 * than touch: there one may climb beside the other, a wall between them.
 *
 * @param middle  where the middle of each place's carriageway is, and half as wide as that is, by the place's number
 * @param roads   the roads the places are along
 * @param crossed the pairs of places one over the other
 * @param lying   which of them are in tunnels
 */
record Touching(List<double[]> middle, Collection<Sampled> roads, Set<Long> crossed, Lying lying) {

    private static final double SAME = 1e3;
    /** How much ground they share at least, edge to edge; and how little they may turn from each other. */
    private static final double SHARED = 200;
    private static final double ASIDE = StrictMath.sin(Math.toRadians(25));
    /** How wide a square the places are sorted into: no two further apart than that touch. */
    private static final double SQUARE = 4_000;

    List<Wishes.Wish> wishes() {
        final int[] road = new int[middle.size()];
        final double[][] ways = new double[middle.size()][];
        final boolean[] under = new boolean[middle.size()];
        final Map<Long, List<Integer>> squares = new HashMap<>();
        int number = 0;
        for (final Sampled one : roads) {
            for (int k = 0; k < one.count(); k++) {
                final int at = one.first() + k;
                road[at] = number;
                under[at] = lying.under(one, one.at(k)) > 0;
                final double heading = Math.toRadians(one.line().at(one.at(k)).heading());
                ways[at] = new double[] {StrictMath.sin(heading), StrictMath.cos(heading)};
                squares.computeIfAbsent(square(at, 0, 0), s -> new ArrayList<>()).add(at);
            }
            number++;
        }
        final List<Wishes.Wish> wishes = new ArrayList<>();
        for (int at = 0; at < road.length; at++) {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    for (final int other : squares.getOrDefault(square(at, i, j), List.of())) {
                        if (other > at && road[other] != road[at] && under[other] == under[at]
                                && beside(at, other, ways)) {
                            wishes.add(new Wishes.Wish(new int[] {at, other}, new double[] {1, -1}, 0, SAME, false));
                        }
                    }
                }
            }
        }
        return wishes;
    }

    /** Whether two places are of roads that share ground there, neither over the other. */
    private boolean beside(final int one, final int other, final double[][] ways) {
        final double[] a = middle.get(one);
        final double[] b = middle.get(other);
        final double dx = b[0] - a[0];
        final double dz = b[1] - a[1];
        final double[] way = ways[one];
        final double across = Math.abs(dx * way[1] - dz * way[0]);
        final double along = Math.abs(dx * way[0] + dz * way[1]);
        final boolean aside = Math.abs(way[0] * ways[other][1] - way[1] * ways[other][0]) < ASIDE;
        // along each other, abreast; or across each other, anywhere one is on the other
        return (aside ? across < a[2] + b[2] - SHARED && along < Sampled.APART / 2
                : Math.hypot(dx, dz) < Math.max(a[2], b[2]))
                && !crossed.contains((long) Math.min(one, other) << 32 | Math.max(one, other));
    }

    private long square(final int at, final int i, final int j) {
        final long across = (long) Math.floor(middle.get(at)[0] / SQUARE) + i;
        final long along = (long) Math.floor(middle.get(at)[1] / SQUARE) + j;
        return across << 32 ^ along & 0xFFFFFFFFL;
    }
}
