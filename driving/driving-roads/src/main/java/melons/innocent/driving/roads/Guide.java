package melons.innocent.driving.roads;

import melons.innocent.road.design.Passage;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;

import java.util.List;
import java.util.Optional;

/**
 * Knows the way along one road after another, in each one's right-hand lane, and how a driver would turn the wheel to
 * keep to it: toward a place a little way ahead. Kept to one car: it remembers how far it has come.
 */
public final class Guide {

    /**
     * A road gone along, from where to where, in centimetres; or a junction gone through.
     *
     * @param road    which, by name
     * @param from    from where along it, or along the way through it
     * @param to      to where
     * @param through the way through it, if it is a junction
     */
    public record Leg(String road, double from, double to, Optional<Passage> through) {

        /** A road's. */
        public Leg(final String road, final double from, final double to) {
            this(road, from, to, Optional.empty());
        }

        /** A junction's. */
        public Leg(final Passage through) {
            this(through.junction(), 0, through.length(), Optional.of(through));
        }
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
    /** Over how long it goes from one lane to another, at most, where it leaves a road or has come onto one. */
    private static final double OVER = 30_000;

    /** How much of a corner it may cut, and how near it looks at the nearest, in centimetres. */
    private static final double CUTS = 25;
    private static final double NEAREST = 220;
    /** How hard it turns and slows down, in centimetres a second a second; and how far ahead it looks for a turn. */
    private static final double TURNING = 250;
    private static final double SLOWING = 200;
    private static final double BRAKING = 15_000;
    private static final double LOOKED = 500;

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

    /** How the wheel is turned, right above nothing, by a car at a place, headed {@code yaw}, at {@code speed}. */
    double wheel(final double x, final double z, final double yaw, final double speed) {
        follow(x, z);
        final double[] target = ahead(Math.min(AHEAD + SECONDS * Math.abs(speed), seen()));
        final double wanted = Math.toDegrees(Math.atan2(target[0] - x, target[1] - z));
        return Math.clamp(TURNED * Math.IEEEremainder(wanted - yaw, 360), -1, 1);
    }

    /** How far ahead it can look and not cut a bend by more than so much: one it is in, or is about to come to. */
    private double seen() {
        double tightest = Double.POSITIVE_INFINITY;
        double s = along;
        int on = leg;
        for (double far = 0; far < AHEAD; far += LOOKED / 5) {
            while (s > legs.get(on).to() && on < legs.size() - 1) {
                s = legs.get(on + 1).from() + s - legs.get(on).to();
                on++;
            }
            tightest = Math.min(tightest, round(legs.get(on), Math.min(s, legs.get(on).to())));
            s += LOOKED / 5;
        }
        return Math.max(NEAREST, Math.sqrt(2 * CUTS * tightest));
    }

    /** How fast it goes, in centimetres a second, that would go {@code speed}: no faster than it can turn ahead. */
    double speed(final double speed) {
        double fit = speed;
        double far = -along;
        for (int on = leg; on < legs.size() && far < BRAKING; on++) {
            final Leg next = legs.get(on);
            final double begins = on == leg ? along : next.from();
            for (double s = begins; s <= next.to() && s - begins + Math.max(0, far) < BRAKING; s += LOOKED) {
                fit = Math.min(fit, Math.sqrt(TURNING * round(next, s) + 2 * SLOWING * (Math.max(0, far) + s
                        - begins)));
            }
            far += next.to() - (on == leg ? 0 : next.from());
        }
        return fit;
    }

    /** How far round a leg goes there. */
    private double round(final Leg on, final double s) {
        return on.through().map(through -> through.sweep().tightest()).orElseGet(() -> 1 / Math.max(1e-9, Math.abs(
                roads.layout().lines().get(on.road()).road().bend().at(s).value())));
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
        if (at.through().isPresent()) {
            final Sweep.Spot spot = at.through().get().at(s);
            return new double[] {spot.x(), spot.z()};
        }
        final Row row = roads.row(at.road(), s);
        double u = lane(row);
        final double over = Math.min(OVER, (at.to() - at.from()) / 2);
        if (on < legs.size() - 1 && !joining(on + 1) && at.to() - s < over) {
            // to the lanes the next road leaves by, before it does, as far as there are any here
            final double there = across(at, at.to(), begins(legs.get(on + 1)));
            u = mixed(Math.clamp(there, Math.min(furthest(row), u), u), u, (at.to() - s) / over);
        } else if (on > 0 && s - at.from() < over) {
            // from where the one before was left, just short of which it still has its lanes
            u = mixed(across(at, at.from(), place(on - 1, legs.get(on - 1).to() - JUST)), u, (s - at.from()) / over);
        }
        return new double[] {row.x(u), row.z(u)};
    }

    /** Where a leg is begun: in its lane, or by the way through. */
    private double[] begins(final Leg next) {
        if (next.through().isPresent()) {
            final Sweep.Spot spot = next.through().get().at(0);
            return new double[] {spot.x(), spot.z()};
        }
        final Row row = roads.row(next.road(), next.from());
        return new double[] {row.x(lane(row)), row.z(lane(row))};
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

    /** The middle of its left-hand lane; of it all, if it has none. */
    private double furthest(final Row row) {
        return row.lines().size() > 1 ? row.lines().getLast() + Math.min(HALF, (row.lines().getFirst() - row.lines()
                .getLast()) / 2) : (row.left() + row.edge()) / 2;
    }

    /** The middle of its right-hand lane, or half a lane in from where that closes; of it all, if it has none. */
    private double lane(final Row row) {
        return row.lines().size() > 1 ? row.lines().getFirst() - Math.min(HALF, (row.lines().getFirst() - row.lines()
                .getLast()) / 2) : (row.left() + row.edge()) / 2;
    }

}
