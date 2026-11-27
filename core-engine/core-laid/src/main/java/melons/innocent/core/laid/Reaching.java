package melons.innocent.core.laid;

import melons.innocent.core.sheet.Line;

import java.util.Optional;

/**
 * How far a solid laid along a line reaches from where its frame begins: found by looking at its corners at so
 * many places along it, once, when the solid is made, and kept by it. It is asked for every tick, so it is never
 * worked out twice.
 *
 * @param looks how many places along the solid are looked at
 */
record Reaching(int looks) {

    /** The furthest of the solid's corners from where its frame begins, a little over for what curves between. */
    double of(final Line line, final double from, final double to, final double left, final double right,
              final double low, final double high, final Optional<Double> foot) {
        double furthest = 0;
        for (int look = 0; look <= looks; look++) {
            final double far = from + (to - from) * look / looks;
            final double way = line.heading(far);
            for (final double aside : new double[] {left, right}) {
                final double across = line.at(far).across() + aside * Math.cos(way);
                final double along = line.at(far).along() - aside * Math.sin(way);
                for (final double up : new double[] {foot.orElse(line.at(far).up() + low), line.at(far).up() + high}) {
                    furthest = Math.max(furthest, Math.sqrt(across * across + up * up + along * along));
                }
            }
        }
        return furthest + (to - from) / looks;
    }
}
