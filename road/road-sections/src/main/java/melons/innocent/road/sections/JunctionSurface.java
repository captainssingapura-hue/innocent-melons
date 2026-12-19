package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * How high a junction's ground is. Each mouth's road, carried on as it lies there, says how high it would be at a
 * place; what they say is put together, each counting one over the square of how far off it is. So at a mouth, and all
 * across it, the ground is as high and as steep as the road there; and nowhere is it higher or lower than all of them
 * say. Where a road leads, what is between its two mouths is one thing in place of those two, and there it is alone.
 */
final class JunctionSurface {

    private static final double HAIR = 1e-7;
    private static final double PERCENT = 100;

    private final List<Counted> counted = new ArrayList<>();

    /** Something that says how high the ground would be, and how far from a place it is. */
    private sealed interface Counted extends Scalar {

        double far(double x, double z);

        double high(double x, double z);
    }

    JunctionSurface(final JunctionSection junction) {
        final List<Mouth> alone = new ArrayList<>(junction.mouths());
        for (final JunctionSection.Lead lead : junction.leads()) {
            counted.add(new Led(junction.mouth(lead.comes()).end(), junction.mouth(lead.goes()).end()));
            alone.removeIf(mouth -> mouth.name().equals(lead.comes()) || mouth.name().equals(lead.goes()));
        }
        alone.forEach(mouth -> counted.add(new Cut(mouth.end())));
    }

    double high(final double x, final double z) {
        double sum = 0;
        double all = 0;
        for (final Counted one : counted) {
            final double far = one.far(x, z);
            if (far < HAIR) {
                return one.high(x, z);
            }
            sum += one.high(x, z) / (far * far);
            all += 1 / (far * far);
        }
        return sum / all;
    }

    /** A road at its mouth: the cut across it, and the plane it lies in there. */
    private record Cut(End end) implements Counted {

        @Override
        public double far(final double x, final double z) {
            return new Line(end.across(0), end.across(end.lanes().width())).far(x, z);
        }

        @Override
        public double high(final double x, final double z) {
            return end.height(x, z);
        }
    }

    /**
     * A road that leads, between its mouths: rising and falling evenly eased from how it lies at the one to how it lies
     * at the other, all across.
     */
    private record Led(End in, End out) implements Counted {

        @Override
        public double far(final double x, final double z) {
            final Pose a = in.across(0);
            final Pose b = out.across(0);
            final Pose c = out.across(out.lanes().width());
            final Pose d = in.across(in.lanes().width());
            final List<Line> round = List.of(new Line(a, b), new Line(b, c), new Line(c, d), new Line(d, a));
            return round.stream().allMatch(line -> line.right(x, z)) ? 0 : round.stream().mapToDouble(line ->
                    line.far(x, z)).min().orElseThrow();
        }

        @Override
        public double high(final double x, final double z) {
            final double come = on(in, x, z);
            final double left = -on(out, x, z);
            final double all = come + left;
            final double t = Math.clamp(come / all, 0, 1);
            final double rises = in.slope().percent() / PERCENT;
            final double risen = out.slope().percent() / PERCENT;
            final double from = in.height(x, z) - rises * come;
            final double to = out.height(x, z) + risen * left;
            return (1 + 2 * t) * (1 - t) * (1 - t) * from + t * (1 - t) * (1 - t) * all * rises + t * t * (3 - 2 * t)
                    * to - t * t * (1 - t) * all * risen;
        }

        /** How far past the cut at {@code end} a place is, the way traffic goes there. */
        private double on(final End end, final double x, final double z) {
            final double way = StrictMath.toRadians(end.at().heading());
            return (x - end.at().x()) * StrictMath.sin(way) + (z - end.at().z()) * StrictMath.cos(way);
        }
    }

    /** A straight line on the map from one place to another. */
    private record Line(Pose from, Pose to) implements Scalar {

        double far(final double x, final double z) {
            final double dx = to.x() - from.x();
            final double dz = to.z() - from.z();
            final double on = Math.clamp(((x - from.x()) * dx + (z - from.z()) * dz) / (dx * dx + dz * dz), 0, 1);
            return StrictMath.hypot(from.x() + on * dx - x, from.z() + on * dz - z);
        }

        /** Whether a place is on its right, going along it, or on it. */
        boolean right(final double x, final double z) {
            return (to.z() - from.z()) * (x - from.x()) - (to.x() - from.x()) * (z - from.z()) >= 0;
        }
    }
}
