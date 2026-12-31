package melons.innocent.grounds.roads.finding;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;

/**
 * Proposes how high a path lies along a line that is known, to be written down: on the land, but nowhere steeper than
 * is said, with as much dug away before a rise as is filled in after it, and nowhere lower than is said. It is a
 * proposal; the specification is what is written, and nobody asks this again.
 *
 * @param land   the land as it lies
 * @param lowest how low it may lie, in the land's own heights, in centimetres: over a lake's water, say
 * @param steep  how steep it may be, up for a way along
 */
public record FittedHeights(Relief land, double lowest, double steep) {

    /** Over how many places, each way, the bumps are taken out of it. */
    private static final int NEAR = 3;

    /** How high it is at each of {@code places} along it, that are {@code apart} from one another, in centimetres. */
    public List<Double> along(final List<Spot> places, final double apart) {
        final double[] ground = places.stream().mapToDouble(one -> Math.max(lowest, land.natural(one.across(), one
                .along()))).toArray();
        final double[] over = ground.clone();
        final double[] under = ground.clone();
        // the lowest that is over the ground and the highest that is under it, neither steeper than may be
        for (int k = 1; k < ground.length; k++) {
            over[k] = Math.max(over[k], over[k - 1] - steep * apart);
            under[k] = Math.min(under[k], under[k - 1] + steep * apart);
        }
        for (int k = ground.length - 2; k >= 0; k--) {
            over[k] = Math.max(over[k], over[k + 1] - steep * apart);
            under[k] = Math.min(under[k], under[k + 1] + steep * apart);
        }
        final List<Double> heights = new ArrayList<>();
        for (int k = 0; k < ground.length; k++) {
            final int near = Math.min(NEAR, Math.min(k, ground.length - 1 - k));
            double sum = 0;
            for (int one = k - near; one <= k + near; one++) {
                sum += (over[one] + under[one]) / 2;
            }
            heights.add(Math.max(lowest, sum / (2 * near + 1)));
        }
        return heights;
    }
}
