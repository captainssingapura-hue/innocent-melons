package melons.innocent.driving.roads;

import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.List;

/**
 * Knows the way along one road after another, in each one's right-hand lane, and how a driver would turn the wheel to
 * keep to it: toward a place a little way ahead. Kept to one car: it remembers how far it has come.
 */
public final class Guide {

    /** A road gone along, from where to where, in centimetres. */
    public record Leg(String road, double from, double to) {
    }

    /** How far ahead a driver looks: so far, and so many seconds' more. */
    private static final double AHEAD = 450;
    private static final double SECONDS = 0.28;
    /** How much the wheel is turned for each degree the place looked at is to one side. */
    private static final double TURNED = 0.16;
    private static final double STEP = 50;
    private static final double SEARCHED = 1_500;
    private static final double HALF = 175;
    private static final double JUST = 5;
    /** How far in from a road's left edge the middle of its left lane is: its shoulder, and half the lane. */
    private static final double IN = 425;
    /** Over how long it goes from one lane to another, at most, where it leaves a road or has come onto one. */
    private static final double OVER = 30_000;

    private final Roads roads;
    private final List<Leg> legs;
    private int leg;
    private double along;

    Guide(final Roads roads, final List<Leg> legs) {
        this.roads = roads;
        this.legs = List.copyOf(legs);
        this.along = legs.getFirst().from();
    }

    /** Where in its lane it starts, and which way that heads: across, along, how high, and round in degrees. */
    double[] start() {
        final Row row = roads.row(legs.getFirst().road(), along);
        final double u = lane(row);
        return new double[] {row.x(u), row.z(u), row.up(), Math.toDegrees(Math.atan2(-row.right().z(),
                row.right().x()))};
    }

    /** Whether it has come to the end. */
    boolean over() {
        return leg == legs.size() - 1 && along >= legs.getLast().to() - STEP;
    }

    /** Which road it is on, and how far along. */
    String road() {
        return legs.get(leg).road();
    }

    double along() {
        return along;
    }

    /** How the wheel is turned, right above nothing, by a car at a place, headed {@code yaw}, at {@code speed}. */
    double wheel(final double x, final double z, final double yaw, final double speed) {
        follow(x, z);
        final double[] target = ahead(AHEAD + SECONDS * Math.abs(speed));
        final double wanted = Math.toDegrees(Math.atan2(target[0] - x, target[1] - z));
        return Math.clamp(TURNED * Math.IEEEremainder(wanted - yaw, 360), -1, 1);
    }

    /** How far from its lane's middle a place is. */
    double off(final double x, final double z) {
        final double[] at = place(leg, along);
        return Math.hypot(x - at[0], z - at[1]);
    }

    private void follow(final double x, final double z) {
        double best = along;
        double least = Double.POSITIVE_INFINITY;
        for (double s = along; s <= Math.min(along + SEARCHED, legs.get(leg).to()); s += STEP) {
            final double[] at = place(leg, s);
            final double off = Math.hypot(at[0] - x, at[1] - z);
            if (off < least) {
                least = off;
                best = s;
            }
        }
        along = best;
        if (along >= legs.get(leg).to() - STEP && leg < legs.size() - 1) {
            leg++;
            along = legs.get(leg).from();
        }
    }

    private double[] ahead(final double far) {
        int on = leg;
        double s = along + far;
        while (s > legs.get(on).to() && on < legs.size() - 1) {
            s = legs.get(on + 1).from() + s - legs.get(on).to();
            on++;
        }
        return place(on, Math.min(s, legs.get(on).to()));
    }

    /** Where it goes, so far along a road of its way: in its lane, but for where it goes over to another. */
    private double[] place(final int on, final double s) {
        final Leg at = legs.get(on);
        final Row row = roads.row(at.road(), s);
        double u = lane(row);
        final double over = Math.min(OVER, (at.to() - at.from()) / 2);
        if (on < legs.size() - 1 && !joining(on + 1) && at.to() - s < over) {
            // to the lanes the next road leaves by, before it does, as far as there are any here
            final Row next = roads.row(legs.get(on + 1).road(), legs.get(on + 1).from());
            final double there = across(at, at.to(), new double[] {next.x(lane(next)), next.z(lane(next))});
            u = mixed(Math.clamp(there, Math.min(row.left() + IN, u), u), u, (at.to() - s) / over);
        } else if (on > 0 && s - at.from() < over) {
            // from where the one before was left, just short of which it still has its lanes
            u = mixed(across(at, at.from(), place(on - 1, legs.get(on - 1).to() - JUST)), u, (s - at.from()) / over);
        }
        return new double[] {row.x(u), row.z(u)};
    }

    /** Whether a road is come onto somewhere along it, and not where it leaves the one before. */
    private boolean joining(final int on) {
        return legs.get(on).from() > 0;
    }

    /** How far across from the line of {@code leg} {@code s} along it a place is. */
    private double across(final Leg leg, final double s, final double[] place) {
        final Row row = roads.row(leg.road(), s);
        return (place[0] - row.x()) * row.right().x() + (place[1] - row.z()) * row.right().z();
    }

    /** {@code from} at nothing and {@code to} at one, gone over to gently. */
    private double mixed(final double from, final double to, final double on) {
        final double share = Math.clamp(on, 0, 1);
        return from + (to - from) * share * share * (3 - 2 * share);
    }

    /** The middle of its right-hand lane, or half a lane in from where that closes; of it all, if it has none. */
    private double lane(final Row row) {
        return row.lines().size() > 1 ? row.lines().getFirst() - Math.min(HALF, (row.lines().getFirst() - row.lines()
                .getLast()) / 2) : (row.left() + row.edge()) / 2;
    }

}
