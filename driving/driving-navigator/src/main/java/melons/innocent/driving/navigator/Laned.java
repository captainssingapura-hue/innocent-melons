package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

/**
 * How a leg of a route is driven in lanes: in the lane it is come on to by, and from some way before its end in the one
 * it is left by, going over from the one to the other little by little. Lanes are counted from the left, the first 1:
 * a road keeping right gains and loses them on its right.
 *
 * @param roads the roads
 * @param leg   the leg
 */
record Laned(Roads roads, Leg leg) implements Scalar {

    /** How far apart along the road the places it is driven through are, in centimetres. */
    static final double EVERY = 200;
    /** How far before its end it is to be in the lane it is left by, at most. */
    private static final double LATE = 30_000;
    /** Over how many places either side a change of lanes is spread. */
    private static final int SPREAD = 25;
    /** How near a leg's ends its road is looked at: just at them, a lane may be gone or not yet there. */
    private static final double WITHIN = 1;

    /** A road straight across, and how far across it a car is to be. */
    record At(Row row, double across) implements Scalar {

        double x() {
            return row.x(across);
        }

        double z() {
            return row.z(across);
        }
    }

    /** The road across where the leg begins; and where it ends. */
    Row first() {
        return row(0);
    }

    Row last() {
        return row(leg.length());
    }

    /**
     * The places it is driven through, come on to at {@code from} across the road, if that is said, and going over from
     * there into lane {@code in}; and left in the middle of lane {@code out}, unless it is where the route ends.
     */
    List<At> driven(final OptionalDouble from, final int in, final int out, final boolean ends) {
        final int count = (int) Math.max(1, Math.ceil(leg.length() / EVERY));
        final List<Row> rows = new ArrayList<>();
        final double[] wanted = new double[count + 1];
        for (int k = 0; k <= count; k++) {
            final double on = leg.length() * k / count;
            rows.add(row(on));
            wanted[k] = middle(rows.get(k), leg.length() - on < Math.min(LATE, leg.length() / 2) ? out : in);
        }
        final double aside = from.isPresent() ? from.getAsDouble() - spread(wanted, 0, ends) : 0;
        final List<At> driven = new ArrayList<>();
        for (int k = 0; k <= count; k++) {
            final double left = Math.max(0, 1 - k / (double) Math.min(2 * SPREAD, count));
            driven.add(new At(rows.get(k), spread(wanted, k, ends) + aside * left * left * (3 - 2 * left)));
        }
        return driven;
    }

    /** What is {@code wanted} round the {@code k}th place, on the average; at the last just that, unless it ends so.
     */
    private double spread(final double[] wanted, final int k, final boolean ends) {
        final int last = wanted.length - 1;
        final int about = ends ? SPREAD : Math.min(SPREAD, last - k);
        return Arrays.stream(wanted, Math.max(0, k - about), Math.min(last, k + about) + 1).average().orElseThrow();
    }

    /** How many lanes {@code row} has. */
    int lanes(final Row row) {
        return Math.max(1, row.lines().size() - 1);
    }

    /** Which lane of {@code row} a place so far across it is in, or nearest. */
    int lane(final Row row, final double across) {
        int best = 1;
        for (int k = 2; k <= lanes(row); k++) {
            best = Math.abs(middle(row, k) - across) < Math.abs(middle(row, best) - across) ? k : best;
        }
        return best;
    }

    /** How far across {@code row} the middle of a lane is: of the last, if it has not so many. */
    double middle(final Row row, final int lane) {
        final List<Double> lines = row.lines();
        if (lines.size() < 2) {
            return (row.left() + row.edge()) / 2;
        }
        // the lines are told from the right
        final int k = lines.size() - 1 - Math.clamp(lane, 1, lines.size() - 1);
        return (lines.get(k) + lines.get(k + 1)) / 2;
    }

    /** The road across, so far on from where the leg begins: round past where the road begins, if need be. */
    private Row row(final double on) {
        final double length = roads.layout().lines().get(leg.road()).road().length();
        final double s = leg.from() + (leg.length() > 2 * WITHIN ? Math.clamp(on, WITHIN, leg.length() - WITHIN) : on);
        return roads.row(leg.road(), s > length ? s - length : s);
    }
}
