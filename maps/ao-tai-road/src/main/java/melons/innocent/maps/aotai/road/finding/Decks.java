package melons.innocent.maps.aotai.road.finding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The cheapest heights for a road whose line is known: at an even slope from each of its places to the next, those far
 * enough apart for any two slopes to go over into each other. It comes to its end level with what it is to meet there.
 *
 * @param apart   how far apart those places are at the least, in metres
 * @param steep   the steepest it may be, as a share
 * @param changes what changing its slope all the way from level to steepest costs, in metres of road
 */
record Decks(double apart, double steep, double changes) {

    /** How many slopes there are from level to the steepest; and how many heights are tried. */
    private static final int SLOPES = 10;
    private static final int HEIGHTS = 700;
    private static final Worth WORTH = new Worth();

    /** A height it comes to so far along, in metres. */
    record Height(double along, double up) {
    }

    /** Somewhere along the road, how high the ground is there, and how high the road is planned. */
    record Under(double along, double ground, double planned) {
    }

    /**
     * What it meets at an end: how high, and for how far from there it is straight and as steep as that is, as a share
     * and told eastward. Where it runs so for no way, there is nothing to meet, and it may begin a little higher or
     * lower.
     */
    record Meets(double up, double rises, double run) {
    }

    /** Along {@code under}, from {@code first} to {@code last}. */
    List<Height> cheapest(final List<Under> under, final Meets first, final Meets last) {
        final double length = under.getLast().along() - last.run() - first.run();
        final int parts = (int) (length / apart);
        final double part = length / parts;
        final double go = first.up() + first.rises() * first.run();
        final double come = last.up() - last.rises() * last.run();
        // where both are to be met, in so many steps as come from the one to the other exactly
        final double most = part * steep / SLOPES;
        final double step = first.run() > 0 ? Math.abs(go - come) / Math.ceil(Math.abs(go - come) / most) : most;
        final double steepest = first.run() > 0 ? step * SLOPES / part : steep;
        final int wide = 2 * SLOPES + 1;
        final double[][] cost = new double[parts + 1][HEIGHTS * wide];
        final int[][] came = new int[parts + 1][HEIGHTS * wide];
        for (final double[] each : cost) {
            Arrays.fill(each, Double.POSITIVE_INFINITY);
        }
        final int begun = (int) Math.round((go - come) / step) + HEIGHTS / 2;
        for (int slope = 0; slope < wide; slope++) {
            cost[0][begun * wide + slope] = first.run() > 0 ? changed((slope - SLOPES) * steepest / SLOPES,
                    first.rises()) : 0;
        }
        for (int k = 0; k < parts; k++) {
            final double from = first.run() + k * part;
            final List<Under> here = under.stream().filter(one -> one.along() >= from && one.along() < from + part)
                    .toList();
            for (int high = SLOPES; high < HEIGHTS - SLOPES; high++) {
                on(cost, came, k, high, here, from, part, come + (high - HEIGHTS / 2) * step, steepest);
            }
        }
        final List<Height> heights = new ArrayList<>(List.of(new Height(first.run() + length, come), new Height(first
                .run() + length + last.run(), last.up())));
        int state = best(cost[parts], HEIGHTS / 2, last.rises(), steepest);
        for (int k = parts; k > 0; k--) {
            state = came[k][state];
            heights.addFirst(new Height(first.run() + (k - 1) * part, come + (state / wide - HEIGHTS / 2) * step));
        }
        if (first.run() > 0) {
            heights.addFirst(new Height(0, first.up()));
        }
        return heights;
    }

    private double changed(final double one, final double other) {
        return changes * Math.abs(one - other) / steep;
    }

    /** On from one height at the {@code k}th place by every slope, whichever it came there by. */
    private void on(final double[][] cost, final int[][] came, final int k, final int high, final List<Under> unders,
                    final double from, final double part, final double up, final double most) {
        final int wide = 2 * SLOPES + 1;
        final double least = Arrays.stream(cost[k], high * wide, (high + 1) * wide).min().orElseThrow();
        if (least == Double.POSITIVE_INFINITY) {
            return;
        }
        for (int slope = -SLOPES; slope <= SLOPES; slope++) {
            final double rises = most * slope / SLOPES;
            double laid = 0;
            for (final Under one : unders) {
                final double here = up + rises * (one.along() - from);
                laid += WORTH.over(here - one.ground()) + WORTH.planned(here - one.planned());
            }
            laid *= part / Math.max(1, unders.size());
            final int to = (high + slope) * wide + slope + SLOPES;
            for (int before = 0; before < wide; before++) {
                final double all = cost[k][high * wide + before] + laid + changes * Math.abs(before - SLOPES - slope)
                        / SLOPES;
                if (all < cost[k + 1][to]) {
                    cost[k + 1][to] = all;
                    came[k + 1][to] = high * wide + before;
                }
            }
        }
    }

    private int best(final double[] cost, final int high, final double rises, final double most) {
        final int wide = 2 * SLOPES + 1;
        int best = high * wide;
        double least = Double.POSITIVE_INFINITY;
        for (int slope = 0; slope < wide; slope++) {
            final double all = cost[high * wide + slope] + changed((slope - SLOPES) * most / SLOPES, rises);
            if (all < least) {
                least = all;
                best = high * wide + slope;
            }
        }
        if (least == Double.POSITIVE_INFINITY) {
            throw new IllegalStateException("no heights come to the end at no more than " + 100 * steep + " %");
        }
        return best;
    }

    /** How high a road by {@code heights} is so far along, its changes of slope not rounded. */
    double at(final List<Height> heights, final double along) {
        int k = 1;
        while (k < heights.size() - 1 && heights.get(k).along() < along) {
            k++;
        }
        final Height a = heights.get(k - 1);
        final Height b = heights.get(k);
        return a.up() + (b.up() - a.up()) * (along - a.along()) / (b.along() - a.along());
    }
}
