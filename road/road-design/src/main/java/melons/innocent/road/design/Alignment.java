package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Vector;
import melons.innocent.math.fingerprint.Fingerprint;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a road's line runs over the map: every place along it from where it starts, its straights straight, its curves
 * round and the spirals between them as they are eased. In centimetres.
 *
 * @param road  the road, worked out
 * @param start where its line starts and which way it heads
 * @param knots its line at places evenly along it, worked out once, each from the one before
 */
public record Alignment(Worked road, Pose start, List<Pose> knots) implements Vector<Pose> {

    /** How far apart its knots are, at most: so little that five looks at its heading place the next to a hair. */
    private static final double APART = 1_000;
    /** Where between two places its heading is looked at, and how much each look counts. */
    private static final double[] LOOKS = {0, 0.538469310105683, 0.906179845938664};
    private static final double[] COUNTS = {0.568888888888889, 0.478628670499366, 0.236926885056189};

    public Alignment {
        knots = List.copyOf(knots);
    }

    /** The line of {@code road} from {@code start}. */
    public Alignment(final Worked road, final Pose start) {
        this(road, start, new Laying(road, start).knots());
    }

    /** Its line {@code s} along it. */
    public Pose at(final double s) {
        final double apart = road.length() / (knots.size() - 1);
        final int knot = Math.clamp((int) (s / apart), 0, knots.size() - 1);
        return new Laying(road, start).from(knots.get(knot), knot * apart, s);
    }

    /** Where it ends. */
    public Pose end() {
        return knots.getLast();
    }

    /**
     * What tells it from any other: two machines that laid the same road out the same have the same, to the last digit
     * of any place, slope, bend, fall or width along it.
     */
    public Fingerprint fingerprint() {
        return new Printed(this).fingerprint();
    }

    /** A line laid place by place. */
    private record Laying(Worked road, Pose start) {

        List<Pose> knots() {
            final int steps = (int) Math.max(1, Math.ceil(road.length() / APART));
            final double step = road.length() / steps;
            final List<Pose> knots = new ArrayList<>(List.of(start));
            for (int k = 0; k < steps; k++) {
                knots.add(from(knots.getLast(), k * step, (k + 1) * step));
            }
            return knots;
        }

        /** The line {@code to} along, from {@code at}, which is {@code from} along. */
        Pose from(final Pose at, final double from, final double to) {
            final double middle = (from + to) / 2;
            final double half = (to - from) / 2;
            double across = 0;
            double along = 0;
            for (int k = 0; k < LOOKS.length; k++) {
                for (final int side : k == 0 ? new int[] {1} : new int[] {-1, 1}) {
                    final double heading = heading(middle + side * half * LOOKS[k]);
                    across += COUNTS[k] * StrictMath.sin(heading);
                    along += COUNTS[k] * StrictMath.cos(heading);
                }
            }
            return new Pose(at.x() + half * across, at.z() + half * along, start.up() + road.risen(to),
                    Math.toDegrees(heading(to)));
        }

        private double heading(final double s) {
            return Math.toRadians(start.heading()) + road.turned(s);
        }
    }
}
