package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Makes a trace into the straights and curves of a road that passes its places within {@code within}, or as near as it
 * can be made to: as few of them as will do. A long trace is gone along a stretch at a time, each stretch begun in the
 * middle of a piece already settled, so the line carries on with no kink or jump.
 *
 * @param easing how long the road takes to go from one curvature to another
 * @param within how far off its places the line may pass, in centimetres
 */
public record Tracer(Easing easing, double within) implements StatelessFunctionalObject {

    /** How long a stretch is fitted at once, and how much of it is settled before going on. */
    private static final double STRETCH = 300_000;
    /** How much shorter a stretch is tried where none so long can be made to pass near enough. */
    private static final double[] SHORTER = {1, 0.6, 0.35};
    private static final double SETTLED = 0.6;
    /** How early along it and how late what is settled may end. */
    private static final double EARLIEST = 0.25;
    private static final double LATEST = 0.85;
    /** How gentle a curve is that is made a straight, if the line still passes near enough. */
    private static final double STRAIGHT = 800_000;
    /** What a piece more may cost, the most first. */
    private static final double[] COSTS = {1e6, 3e5, 1e5, 4e4, 1.5e4, 6e3, 2.5e3, 1e3, 400, 150};

    /** {@code trace} made into a road's line. */
    public Traced traced(final Trace trace) {
        final List<double[]> settled = new ArrayList<>();
        double[] start = null;
        Trace left = trace;
        double[] from = null;
        double bend = 0;
        while (left != null) {
            final Reached reached = reached(left, start, bend);
            final int last = reached.last();
            final boolean ends = last == left.places().size() - 1;
            final Arcs arcs = reached.arcs();
            from = from == null ? arcs.start() : from;
            final double cut = ends ? arcs.length() : middle(arcs);
            settle(settled, arcs, cut);
            if (ends) {
                left = null;
            } else {
                start = at(arcs, cut);
                bend = settled.getLast()[1];
                left = beyond(left, last, arcs, start, cut);
            }
        }
        return new Traced(new Pose(from[0], from[1], 0, Math.toDegrees(from[2])), settled.stream()
                .map(piece -> new Traced.Piece(piece[0], bend(piece[1]))).toList());
    }

    /** A stretch fitted: up to which place, by what line, and how far off it is at most. */
    private record Reached(int last, Arcs arcs, double furthest) {
    }

    /** The longest stretch from the trace's start whose line passes near enough; or whichever passes nearest. */
    private Reached reached(final Trace trace, final double[] start, final double bend) {
        Reached nearest = null;
        for (final double shorter : SHORTER) {
            final int last = reach(trace, STRETCH * shorter);
            final Trace part = trace.part(0, last);
            final Arcs arcs = fitted(part, start, bend);
            final Reached reached = new Reached(last, arcs, new Misses(arcs.line(), part, part.stations())
                    .furthest());
            if (reached.furthest() <= 2 * within) {
                return reached;
            }
            nearest = nearest == null || reached.furthest() < nearest.furthest() ? reached : nearest;
        }
        return nearest;
    }

    /** The last place of a stretch from the trace's start: the trace's last, if what would be left is little. */
    private int reach(final Trace trace, final double stretch) {
        final double[] stations = trace.stations();
        final int n = stations.length - 1;
        int last = 0;
        while (last < n && (stations[last] < stretch || last < 3)) {
            last++;
        }
        return stations[n] - stations[last] < stretch / 3 ? n : last;
    }

    /** The line of fewest pieces that passes near enough; the nearest, if none does. */
    private Arcs fitted(final Trace trace, final double[] start, final double bend) {
        Arcs nearest = null;
        double least = Double.POSITIVE_INFINITY;
        for (final double cost : COSTS) {
            final Arcs seed = new Pieces(trace, cost).arcs(start, bend, easing);
            final Arcs loose = new Moving(trace).nearest(seed, start == null);
            for (final Arcs arcs : List.of(new Moving(trace).nearest(loose.straightened(STRAIGHT), start == null),
                    loose)) {
                final double furthest = new Misses(arcs.line(), trace, trace.stations()).furthest();
                if (furthest < least) {
                    least = furthest;
                    nearest = arcs;
                }
                if (furthest <= within) {
                    return arcs;
                }
            }
        }
        return nearest;
    }

    /**
     * The middle of a piece about so far along the line as is settled at once: of those near there, the one with the
     * most room between its changes, so that neither reaches its middle.
     */
    private double middle(final Arcs arcs) {
        final double[][] changes = arcs.changes();
        double end = 0;
        double most = Double.NEGATIVE_INFINITY;
        double middle = arcs.length() * SETTLED;
        for (int k = 0; k < arcs.pieces(); k++) {
            final double length = arcs.lengths()[k];
            final double at = end + length / 2;
            final double room = length - Math.max(k == 0 ? 0 : changes[k - 1][1],
                    k == arcs.pieces() - 1 ? 0 : changes[k][1]);
            if (at > EARLIEST * arcs.length() && at < LATEST * arcs.length() && room > most) {
                most = room;
                middle = at;
            }
            end += length;
        }
        return middle;
    }

    /** Adds the line's pieces up to {@code cut} to those settled, the first carrying on the last. */
    private void settle(final List<double[]> settled, final Arcs arcs, final double cut) {
        double end = 0;
        for (int k = 0; k < arcs.pieces() && end < cut - 1e-6; k++) {
            final double length = Math.min(arcs.lengths()[k], cut - end);
            if (!settled.isEmpty() && settled.getLast()[1] == arcs.bends()[k]) {
                settled.getLast()[0] += length;
            } else {
                settled.add(new double[] {length, arcs.bends()[k]});
            }
            end += arcs.lengths()[k];
        }
    }

    /** Where the line is {@code cut} along, and its heading. */
    private double[] at(final Arcs arcs, final double cut) {
        int k = 0;
        double end = 0;
        final List<Double> bends = new ArrayList<>();
        final List<Double> lasting = new ArrayList<>();
        while (end < cut - 1e-6) {
            bends.add(arcs.bends()[k]);
            lasting.add(Math.min(arcs.lengths()[k], cut - end));
            end += arcs.lengths()[k++];
        }
        final double[][] line = new Arcs(arcs.start(), bends.stream().mapToDouble(b -> b).toArray(),
                lasting.stream().mapToDouble(l -> l).toArray(), new boolean[bends.size()], easing).line();
        return line[line.length - 1];
    }

    /** What of the trace is left past {@code cut} along the line, from where the line is there. */
    private Trace beyond(final Trace trace, final int last, final Arcs arcs, final double[] start, final double cut) {
        final Trace part = trace.part(0, last);
        final double[][] each = new Misses(arcs.line(), part, part.stations()).each();
        final List<Trace.Place> places = new ArrayList<>(List.of(new Trace.Place(start[0], start[1])));
        for (int k = 0; k < trace.places().size(); k++) {
            if (k > last || each[k][1] > cut + 1) {
                places.add(trace.places().get(k));
            }
        }
        return new Trace(places);
    }

    private Bend bend(final double curvature) {
        return curvature == 0 ? new Bend.Straight() : new Bend.Curve(1 / Math.abs(curvature),
                curvature > 0 ? Side.RIGHT : Side.LEFT);
    }
}
