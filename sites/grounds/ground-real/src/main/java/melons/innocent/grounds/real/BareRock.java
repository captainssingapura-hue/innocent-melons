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

    private static final Exposed EXPOSED = new Exposed();

    /**
     * Whether it is bare at a spot that faces so much upward, of one, of a land as high as {@code high} says, where
     * else there would be {@code covers}: woods, grass, or its own scree.
     */
    boolean at(final double across, final double along, final double upward, final Ground covers,
               final DoubleBinaryOperator high) {
        final double steep = Math.toDegrees(Math.acos(Math.clamp(upward, 0, 1)));
        final double bares = stone.bares(covers);
        if (steep <= bares - Exposed.MOST) {
            return false;
        }
        return steep + EXPOSED.shaped(across, along, high) + EXPOSED.chanced(across, along) > bares;
    }
}
