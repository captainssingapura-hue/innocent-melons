package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.Vector;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * A way over a junction's ground from one place, going on as it came there, to another, where it goes on as that says:
 * an edge of the ground from a mouth to the next, or what is driven from a lane to another. Where the two ways meet
 * ahead of the one and behind the other it is straight, an arc, and straight again; everywhere else it is one smooth
 * curve.
 *
 * @param points places along it, near each other, from its start to its end
 * @param radius how far round its arc is, in centimetres; nothing nearer than any, where it has none
 */
public record Sweep(List<Spot> points, double radius) implements Vector<Sweep.Spot> {

    /** How far round an arc goes from one place to the next, at most, in radians; and how many places a curve has. */
    private static final double TURN = Math.toRadians(4);
    private static final int MANY = 32;
    /** Ways that turn from each other by less are one way, and by more come back on themselves. */
    private static final double LEAST = Math.toRadians(1);
    private static final double MOST = Math.toRadians(170);

    /** A place on the map, in centimetres. */
    public record Spot(double x, double z) implements Scalar {

        Spot toward(final Way way, final double far) {
            return new Spot(x + far * way.x(), z + far * way.z());
        }

        double from(final Spot other) {
            return StrictMath.hypot(x - other.x, z - other.z);
        }
    }

    /** A way over the map, one long. */
    public record Way(double x, double z) implements Scalar {

        /** The way a pose heads. */
        public Way(final Pose at) {
            this(StrictMath.sin(Math.toRadians(at.heading())), StrictMath.cos(Math.toRadians(at.heading())));
        }

        Way back() {
            return new Way(-x, -z);
        }

        /** The way to the right of it. */
        Way right() {
            return new Way(z, -x);
        }

        double along(final Way other) {
            return x * other.x + z * other.z;
        }

        /** How much {@code other} turns to the right from it: the sine of it. */
        double turned(final Way other) {
            return z * other.x - x * other.z;
        }
    }

    public Sweep {
        points = List.copyOf(points);
    }

    /** From {@code start}, going {@code leaving}, to {@code end}, going {@code coming}; no wider round than that. */
    public Sweep(final Spot start, final Way leaving, final Spot end, final Way coming, final double radius) {
        this(new Drawn(start, leaving, end, coming), radius);
    }

    private Sweep(final Drawn drawn, final double radius) {
        this(drawn.meets() ? drawn.arced(drawn.round(radius)) : drawn.curved(), drawn.meets() ? drawn.round(radius)
                : Double.POSITIVE_INFINITY);
    }

    /** How long it is. */
    public double length() {
        double length = 0;
        for (int k = 1; k < points.size(); k++) {
            length += points.get(k).from(points.get(k - 1));
        }
        return length;
    }

    /** How far round it goes where it turns most sharply; nothing nearer than any, where it is straight. */
    public double tightest() {
        double tightest = Double.POSITIVE_INFINITY;
        for (int k = 2; k < points.size(); k++) {
            final Spot a = points.get(k - 2);
            final Spot b = points.get(k - 1);
            final Spot c = points.get(k);
            final double twice = Math.abs((b.x() - a.x()) * (c.z() - a.z()) - (b.z() - a.z()) * (c.x() - a.x()));
            if (twice > 1e-6 * a.from(c)) {
                tightest = Math.min(tightest, a.from(b) * b.from(c) * c.from(a) / (2 * twice));
            }
        }
        return tightest;
    }

    /** The two ends of it, and which way it goes at each. */
    private record Drawn(Spot start, Way leaving, Spot end, Way coming) {

        private double turn() {
            return StrictMath.acos(Math.clamp(leaving.along(coming), -1, 1));
        }

        /** How far on from its start the two ways meet, and how far back from its end. */
        private double on() {
            final Way over = new Way(end.x() - start.x(), end.z() - start.z());
            return over.turned(coming) / leaving.turned(coming);
        }

        private double back() {
            final Way over = new Way(end.x() - start.x(), end.z() - start.z());
            return leaving.turned(over) / leaving.turned(coming);
        }

        boolean meets() {
            return turn() > LEAST && turn() < MOST && on() > 0 && back() > 0;
        }

        /** How far round it goes there: as is asked, or as there is room for. */
        double round(final double radius) {
            return Math.min(radius, Math.min(on(), back()) / StrictMath.tan(turn() / 2));
        }

        List<Spot> arced(final double radius) {
            final double taken = radius * StrictMath.tan(turn() / 2);
            final Spot from = start.toward(leaving, on() - taken);
            final double side = Math.signum(leaving.turned(coming));
            final Spot middle = from.toward(leaving.right(), side * radius);
            final List<Spot> points = new ArrayList<>(List.of(start));
            final int steps = (int) Math.max(1, Math.ceil(turn() / TURN));
            for (int k = 0; k <= steps; k++) {
                final double gone = turn() * k / steps;
                added(points, middle.toward(leaving.right(), -side * radius * StrictMath.cos(gone))
                        .toward(leaving, radius * StrictMath.sin(gone)));
            }
            added(points, end);
            return points;
        }

        /** A curve whose handles are as an arc's would be that turns as much: straight, and a half round, as well. */
        List<Spot> curved() {
            final double far = start.from(end);
            final double handle = far * (turn() < LEAST ? 1.0 / 3 : 2.0 / 3 * StrictMath.tan(turn() / 4)
                    / StrictMath.sin(turn() / 2));
            final Spot one = start.toward(leaving, handle);
            final Spot other = end.toward(coming, -handle);
            final List<Spot> points = new ArrayList<>();
            for (int k = 0; k <= MANY; k++) {
                final double t = (double) k / MANY;
                final double u = 1 - t;
                final double[] of = {u * u * u, 3 * u * u * t, 3 * u * t * t, t * t * t};
                points.add(new Spot(of[0] * start.x() + of[1] * one.x() + of[2] * other.x() + of[3] * end.x(),
                        of[0] * start.z() + of[1] * one.z() + of[2] * other.z() + of[3] * end.z()));
            }
            return points;
        }

        private void added(final List<Spot> points, final Spot spot) {
            if (points.getLast().from(spot) > 1e-3) {
                points.add(spot);
            }
        }
    }
}
