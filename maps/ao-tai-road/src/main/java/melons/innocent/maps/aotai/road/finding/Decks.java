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
     * Along {@code under}, beginning about {@code first} high, and ending {@code last} high at the end of a straight
     * {@code run} long that rises by {@code rises}, as a share.
     */
    List<Height> cheapest(final List<Under> under, final double first, final double last, final double rises,
                          final double run) {
        final double length = under.getLast().along() - run;
        final int parts = (int) (length / apart);
        final double part = length / parts;
        final double step = part * steep / SLOPES;
        final double come = last - rises * run;
        final int wide = 2 * SLOPES + 1;
        final double[][] cost = new double[parts + 1][HEIGHTS * wide];
        final int[][] came = new int[parts + 1][HEIGHTS * wide];
        for (final double[] each : cost) {
            Arrays.fill(each, Double.POSITIVE_INFINITY);
        }
        final int begun = (int) Math.round((first - come) / step) + HEIGHTS / 2;
        Arrays.fill(cost[0], begun * wide, (begun + 1) * wide, 0);
        for (int k = 0; k < parts; k++) {
            final double from = k * part;
            final List<Under> here = under.stream().filter(one -> one.along() >= from && one.along() < from + part)
                    .toList();
            for (int high = SLOPES; high < HEIGHTS - SLOPES; high++) {
                on(cost, came, k, high, here, from, part, come + (high - HEIGHTS / 2) * step);
            }
        }
        final List<Height> heights = new ArrayList<>(List.of(new Height(length, come), new Height(length + run, last)));
        int state = best(cost[parts], HEIGHTS / 2, rises);
        for (int k = parts; k > 0; k--) {
            state = came[k][state];
            heights.addFirst(new Height((k - 1) * part, come + (state / wide - HEIGHTS / 2) * step));
        }
        return heights;
    }

    /** On from one height at the {@code k}th place by every slope, whichever it came there by. */
    private void on(final double[][] cost, final int[][] came, final int k, final int high, final List<Under> unders,
                    final double from, final double part, final double up) {
        final int wide = 2 * SLOPES + 1;
        final double least = Arrays.stream(cost[k], high * wide, (high + 1) * wide).min().orElseThrow();
        if (least == Double.POSITIVE_INFINITY) {
            return;
        }
        for (int slope = -SLOPES; slope <= SLOPES; slope++) {
            final double rises = steep * slope / SLOPES;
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

    private int best(final double[] cost, final int high, final double rises) {
        final int wide = 2 * SLOPES + 1;
        int best = high * wide;
        double least = Double.POSITIVE_INFINITY;
        for (int slope = 0; slope < wide; slope++) {
            final double all = cost[high * wide + slope] + changes * Math.abs((slope - SLOPES) * steep / SLOPES - rises)
                    / steep;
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
