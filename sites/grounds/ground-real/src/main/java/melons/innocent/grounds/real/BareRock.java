package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;

import java.util.function.DoubleBinaryOperator;

/**
 * Where rock stands bare on a slope: one rule for every place, told only what kind of rock it is there. The steeper a
 * slope the likelier it is bare, and there is no one steepness where soil ends: some faces are bare well before others.
 * A spur or a crest is bared sooner, as what loosens there falls away, and a gully later, as it gathers there. The rest
 * is by chance worked out from where a spot is, the same every time, in patches some tens of metres across.
 *
 * @param stone the kind of rock
 */
record BareRock(Stone stone) {

    /** How far to every side the land is looked at, to tell a crest from a gully, in centimetres. */
    private static final double ASIDE = 6_000;
    /** How many degrees standing out or lying in counts for at most, and how much of its own steepness it counts. */
    private static final double SHAPED = 6;
    private static final double COUNTED = 0.6;
    /** How many degrees either way chance counts for at most. */
    private static final double CHANCED = 6;
    /** How large the patches are, in centimetres: broad ones, and smaller ones that break their edges. */
    private static final Mottled BROAD = new Mottled(9_000, 1);
    private static final Mottled SMALL = new Mottled(3_500, 2);
    private static final double BROADLY = 0.6;

    /**
     * Whether it is bare at a spot that faces so much upward, of one, of a land as high as {@code high} says, where
     * else there would be {@code covers}: woods, grass, or its own scree.
     */
    boolean at(final double across, final double along, final double upward, final Ground covers,
               final DoubleBinaryOperator high) {
        final double steep = Math.toDegrees(Math.acos(Math.clamp(upward, 0, 1)));
        final double bares = stone.bares(covers);
        if (steep <= bares - SHAPED - CHANCED) {
            return false;
        }
        return steep + shaped(across, along, high) + chanced(across, along) > bares;
    }

    /** How many degrees a spot's standing out over the land round it counts for; less than none, where it lies in. */
    private double shaped(final double across, final double along, final DoubleBinaryOperator high) {
        final double round = (high.applyAsDouble(across + ASIDE, along) + high.applyAsDouble(across - ASIDE, along)
                + high.applyAsDouble(across, along + ASIDE) + high.applyAsDouble(across, along - ASIDE)) / 4;
        final double out = Math.toDegrees(Math.atan((high.applyAsDouble(across, along) - round) / ASIDE));
        return Math.clamp(COUNTED * out, -SHAPED, SHAPED);
    }

    private double chanced(final double across, final double along) {
        final double both = BROADLY * BROAD.at(across, along) + (1 - BROADLY) * SMALL.at(across, along);
        return CHANCED * (2 * both - 1);
    }
}
