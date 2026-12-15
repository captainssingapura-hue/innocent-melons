package melons.innocent.core.laid;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Line;

import java.util.Optional;

/**
 * How far a solid laid along a line reaches: found by looking at its corners at so many places along it, once,
 * when the solid is made, and kept by it. It is asked for every tick, so it is never worked out twice.
 *
 * @param looks how many places along the solid are looked at
 */
record Reaching(int looks) {

    /** How far the solid reaches, a little over every way for what curves between the places looked at. */
    Reached of(final Line line, final double from, final double to, final double left, final double right,
               final double low, final double high, final Optional<Double> foot) {
        final double[] least = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
        final double[] most = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};
        double furthest = 0;
        for (int look = 0; look <= looks; look++) {
            final double far = from + (to - from) * look / looks;
            final double way = line.heading(far);
            for (final double aside : new double[] {left, right}) {
                final double across = line.at(far).across() + aside * Math.cos(way);
                final double along = line.at(far).along() - aside * Math.sin(way);
                for (final double up : new double[] {foot.orElse(line.at(far).up() + low), line.at(far).up() + high}) {
                    final double[] corner = {across, up, along};
                    for (int way3 = 0; way3 < 3; way3++) {
                        least[way3] = Math.min(least[way3], corner[way3]);
                        most[way3] = Math.max(most[way3], corner[way3]);
                    }
                    furthest = Math.max(furthest, Math.sqrt(across * across + up * up + along * along));
                }
            }
        }
        final double over = (to - from) / looks;
        return new Reached(furthest + over, new Spot(least[0] - over, least[1] - over, least[2] - over),
                new Spot(most[0] + over, most[1] + over, most[2] + over));
    }
}
