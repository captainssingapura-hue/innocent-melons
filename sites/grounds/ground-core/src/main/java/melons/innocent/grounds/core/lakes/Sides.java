package melons.innocent.grounds.core.lakes;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * How deep a lake would be if the valley's sides ran on down under its water as they come down to its shore: at any
 * spot as deep as the shallowest that any side makes it. A steep side goes down fast and a gentle one slowly, so the
 * deep water lies nearer the steep shore, and off a flat of gravel it is shallow for a long way.
 */
final class Sides {

    /** How far apart the shore is asked how steep the land is there, and how far off, twice, the land is asked. */
    private static final double APART = 1_000;
    private static final double OFF = 3_000;
    /** Over how much shore, each way, the steepness is evened. */
    private static final double EVENED = 6_000;
    /** No side is gentler than this nor steeper than that, up for a way out: a flat goes down somewhat, too. */
    private static final double LEAST = 0.03;
    private static final double MOST = 1.2;

    private final List<Shore.Step> steps;
    private final double[] steep;

    /** Those round {@code shore}, whose water stands at {@code level} in land as high as {@code high} says. */
    Sides(final Shore shore, final double level, final DoubleBinaryOperator high) {
        this.steps = shore.steps(APART);
        final double[] each = new double[steps.size()];
        for (int at = 0; at < each.length; at++) {
            final Spot spot = steps.get(at).spot();
            final Spot once = spot.plus(steps.get(at).out().times(OFF));
            final Spot twice = spot.plus(steps.get(at).out().times(2 * OFF));
            each[at] = (high.applyAsDouble(once.across(), once.along()) - level) / OFF / 2 + (high.applyAsDouble(twice
                    .across(), twice.along()) - level) / (2 * OFF) / 2;
        }
        this.steep = evened(each);
    }

    private double[] evened(final double[] each) {
        final List<Double> evened = new ArrayList<>();
        final double round = steps.getLast().gone() + steps.getFirst().gone();
        for (final Shore.Step step : steps) {
            double sum = 0;
            int many = 0;
            for (int other = 0; other < each.length; other++) {
                final double apart = Math.abs(steps.get(other).gone() - step.gone());
                if (Math.min(apart, round - apart) <= EVENED) {
                    sum += each[other];
                    many++;
                }
            }
            evened.add(Math.clamp(sum / many, LEAST, MOST));
        }
        return evened.stream().mapToDouble(Double::doubleValue).toArray();
    }

    /** How deep they would make a spot in the lake. */
    double deep(final double across, final double along) {
        double least = Double.MAX_VALUE;
        for (int at = 0; at < steep.length; at++) {
            final Spot spot = steps.get(at).spot();
            least = Math.min(least, steep[at] * Math.hypot(across - spot.across(), along - spot.along()));
        }
        return least;
    }
}
