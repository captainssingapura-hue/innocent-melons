package melons.innocent.singapore.drive;

import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.List;

/**
 * Knows the way along one road after another, in each one's right-hand lane, and how a driver would turn the wheel to
 * keep to it: toward a place a little way ahead. Kept to one car: it remembers how far it has come.
 */
final class Guide {

    /** A road gone along, from where to where, in centimetres. */
    record Leg(String road, double from, double to) {
    }

    /** How far ahead a driver looks: so far, and so many seconds' more. */
    private static final double AHEAD = 450;
    private static final double SECONDS = 0.28;
    /** How much the wheel is turned for each degree the place looked at is to one side. */
    private static final double TURNED = 0.16;
    private static final double STEP = 50;
    private static final double SEARCHED = 1_500;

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
        final Row row = roads.row(road(), along);
        return Math.hypot(x - row.x(lane(row)), z - row.z(lane(row)));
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

    private double[] place(final int on, final double s) {
        final Row row = roads.row(legs.get(on).road(), s);
        return new double[] {row.x(lane(row)), row.z(lane(row))};
    }

    /** The middle of its right-hand lane; of it all, if it has none. */
    private double lane(final Row row) {
        return row.lines().size() > 1 ? (row.lines().get(0) + row.lines().get(1)) / 2 : (row.left() + row.edge()) / 2;
    }

}
