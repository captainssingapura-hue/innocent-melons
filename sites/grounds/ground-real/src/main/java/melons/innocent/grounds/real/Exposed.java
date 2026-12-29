package melons.innocent.grounds.real;

import java.util.function.DoubleBinaryOperator;

/**
 * How many degrees steeper than it is a spot of a slope counts for, when it is asked whether anything stays on it: a
 * crest loses what lies on it sooner than a gully does, which gathers it. The rest is by chance worked out from where
 * the spot is, the same every time, in patches some tens of metres across; so rock that stands bare in a slope is where
 * snow slides off it as well.
 */
final class Exposed {

    /** How far to every side the land is looked at, to tell a crest from a gully, in centimetres. */
    private static final double ASIDE = 6_000;
    /** How many degrees standing out or lying in counts for at most, and how much of its own steepness it counts. */
    private static final double SHAPED = 6;
    private static final double COUNTED = 0.6;
    /** How many degrees either way chance counts for at most. */
    static final double CHANCED = 6;
    /** How many it is at most of both. */
    static final double MOST = SHAPED + CHANCED;
    /** How large the patches are, in centimetres: broad ones, and smaller ones that break their edges. */
    private static final Mottled BROAD = new Mottled(9_000, 1);
    private static final Mottled SMALL = new Mottled(3_500, 2);
    private static final double BROADLY = 0.6;

    /** How many degrees a spot's standing out over the land round it counts for; less than none, where it lies in. */
    double shaped(final double across, final double along, final DoubleBinaryOperator high) {
        final double round = (high.applyAsDouble(across + ASIDE, along) + high.applyAsDouble(across - ASIDE, along)
                + high.applyAsDouble(across, along + ASIDE) + high.applyAsDouble(across, along - ASIDE)) / 4;
        final double out = Math.toDegrees(Math.atan((high.applyAsDouble(across, along) - round) / ASIDE));
        return Math.clamp(COUNTED * out, -SHAPED, SHAPED);
    }

    /** How many it counts for by chance. */
    double chanced(final double across, final double along) {
        final double both = BROADLY * BROAD.at(across, along) + (1 - BROADLY) * SMALL.at(across, along);
        return CHANCED * (2 * both - 1);
    }
}
