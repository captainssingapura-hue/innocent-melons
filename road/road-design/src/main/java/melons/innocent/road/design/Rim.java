package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The outer edge of ground that traffic goes round on: a circle, with a corner wherever a road comes to it.
 *
 * @param middle its middle
 * @param radius how far round it is, in centimetres
 */
record Rim(Sweep.Spot middle, double radius) implements Scalar {

    /** How far round an arc goes from one place to the next, at most, in radians. */
    private static final double TURN = Math.toRadians(4);
    private static final double HAIR = 1;
    /** Where between its ends a way that goes round is round, of all the way. */
    private static final List<Double> ROUND = List.of(1.0 / 6, 0.5, 5.0 / 6);

    /** A corner from a road's edge onto it: its middle, where it leaves the road's edge and where it is on the rim. */
    private record Corner(Sweep.Spot middle, Sweep.Spot edge, Sweep.Spot rim) {
    }

    /**
     * The edge from {@code one}'s right to {@code next}'s left, with the clock, by way of it, its corners {@code
     * round}; nothing, where the two are too near together for any of it to be between them, or are within it.
     */
    Optional<Sweep> edge(final Opening one, final Opening next, final double round) {
        final Sweep.Spot from = one.at(one.right());
        final Sweep.Spot to = next.at(next.left());
        final Optional<Corner> first = corner(from, one.way().back(), one.way().right(), round);
        final Optional<Corner> last = corner(to, next.way().back(), next.way().right().back(), round);
        if (first.isEmpty() || last.isEmpty()) {
            return Optional.empty();
        }
        final double gone = (way(middle, last.get().rim()) - way(middle, first.get().rim()) + 2 * Math.PI)
                % (2 * Math.PI);
        if (gone > Math.PI) {
            return Optional.empty();
        }
        final List<Sweep.Spot> points = new ArrayList<>(List.of(from));
        arc(points, first.get().middle(), first.get().edge(), first.get().rim());
        arc(points, middle, first.get().rim(), last.get().rim());
        arc(points, last.get().middle(), last.get().rim(), last.get().edge());
        added(points, to);
        return Optional.of(new Sweep(points, round));
    }

    /**
     * A way within it from a place, going on as it came there, to another, going on as that says: round so {@code far}
     * from the middle between the two, the shorter way.
     */
    Sweep within(final Sweep.Spot start, final Sweep.Way leaving, final Sweep.Spot end, final Sweep.Way coming,
                 final double far) {
        final double from = way(middle, start);
        final double turn = Math.IEEEremainder(way(middle, end) - from, 2 * Math.PI);
        final double on = Math.signum(turn);
        final List<Sweep.Spot> points = new ArrayList<>(List.of(start));
        Sweep.Way before = leaving;
        for (final double part : ROUND) {
            final double way = from + turn * part;
            final Sweep.Way round = new Sweep.Way(on * StrictMath.cos(way), -on * StrictMath.sin(way));
            joined(points, before, new Sweep.Spot(middle.x() + far * StrictMath.sin(way), middle.z() + far
                    * StrictMath.cos(way)), round);
            before = round;
        }
        joined(points, before, end, coming);
        return new Sweep(points, Double.POSITIVE_INFINITY);
    }

    /**
     * The edge of the island from {@code one}'s right to {@code next}'s left, where both are within it: round its
     * middle, as far from that as the two are, the way {@code toward} is. Nothing, where either is not within it.
     */
    Optional<Sweep> island(final Opening one, final Opening next, final Sweep.Spot toward) {
        final Sweep.Spot from = one.at(one.right());
        final Sweep.Spot to = next.at(next.left());
        if (from.from(middle) > radius - HAIR || to.from(middle) > radius - HAIR) {
            return Optional.empty();
        }
        final double start = way(middle, from);
        final double shorter = Math.IEEEremainder(way(middle, to) - start, 2 * Math.PI);
        final double half = start + shorter / 2;
        final boolean away = StrictMath.sin(half) * (toward.x() - middle.x()) + StrictMath.cos(half) * (toward.z()
                - middle.z()) < 0;
        final double turn = away ? shorter - Math.signum(shorter) * 2 * Math.PI : shorter;
        final int steps = (int) Math.max(1, Math.ceil(Math.abs(turn) / TURN));
        final List<Sweep.Spot> points = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            final double far = from.from(middle) + (to.from(middle) - from.from(middle)) * k / steps;
            final double way = start + turn * k / steps;
            points.add(new Sweep.Spot(middle.x() + far * StrictMath.sin(way), middle.z() + far * StrictMath.cos(way)));
        }
        return Optional.of(new Sweep(points, Double.POSITIVE_INFINITY));
    }

    /** A corner {@code round} from an edge that goes {@code in} from {@code at}, what is past it being {@code out}. */
    private Optional<Corner> corner(final Sweep.Spot at, final Sweep.Way in, final Sweep.Way out, final double round) {
        final Sweep.Spot start = at.toward(out, round);
        final Sweep.Way over = new Sweep.Way(start.x() - middle.x(), start.z() - middle.z());
        final double half = over.along(in);
        final double under = half * half - over.along(over) + (radius + round) * (radius + round);
        // a mouth a little within the rim begins its corner where it is
        final double on = Math.max(0, -half - StrictMath.sqrt(Math.max(0, under)));
        if (under < 0 || -half - StrictMath.sqrt(Math.max(0, under)) < -round) {
            return Optional.empty();
        }
        final Sweep.Spot turns = start.toward(in, on);
        final double part = radius / (radius + round);
        return Optional.of(new Corner(turns, at.toward(in, on), new Sweep.Spot(middle.x() + part * (turns.x() - middle
                .x()), middle.z() + part * (turns.z() - middle.z()))));
    }

    /** Places round {@code about} from {@code from} to {@code to}, the shorter way. */
    private void arc(final List<Sweep.Spot> points, final Sweep.Spot about, final Sweep.Spot from,
                     final Sweep.Spot to) {
        final double start = way(about, from);
        final double turn = Math.IEEEremainder(way(about, to) - start, 2 * Math.PI);
        final double far = from.from(about);
        final int steps = (int) Math.max(1, Math.ceil(Math.abs(turn) / TURN));
        for (int k = 0; k <= steps; k++) {
            final double way = start + turn * k / steps;
            added(points, new Sweep.Spot(about.x() + far * StrictMath.sin(way), about.z() + far * StrictMath.cos(
                    way)));
        }
    }

    private void joined(final List<Sweep.Spot> points, final Sweep.Way leaving, final Sweep.Spot to,
                        final Sweep.Way coming) {
        new Sweep(points.getLast(), leaving, to, coming, Double.POSITIVE_INFINITY).points().forEach(spot ->
                added(points, spot));
    }

    private void added(final List<Sweep.Spot> points, final Sweep.Spot spot) {
        if (points.getLast().from(spot) > 1e-3) {
            points.add(spot);
        }
    }

    private double way(final Sweep.Spot from, final Sweep.Spot to) {
        return StrictMath.atan2(to.x() - from.x(), to.z() - from.z());
    }
}
