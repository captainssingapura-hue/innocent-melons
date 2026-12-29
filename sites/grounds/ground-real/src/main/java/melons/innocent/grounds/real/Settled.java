package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;

import java.util.function.DoubleBinaryOperator;

/**
 * Where snow stays on the ground: one rule for every place and every month, told only how deep it would lie on level
 * ground. Gentle ground keeps all of it, and the steeper a slope the less, until a face keeps none; so deep snow
 * covers steeper ground than a dusting does. It slides off a crest sooner than out of a gully, and is deep here and
 * thin there ({@link Exposed}), so it ends in patches and not along a line. And it lies further down on slopes that
 * face away from the sun than on those that face it. The steepnesses and the heights are estimates.
 *
 * @param north how far north of the equator the land is, in degrees; less than nothing, south of it
 */
public record Settled(double north) {

    /** Up to how many degrees a slope keeps all its snow, and from how many it keeps none. */
    private static final double KEEPS = 35;
    private static final double SHEDS = 62;
    /** How deep it must lie to cover the ground, in centimetres. */
    private static final double COVERS = 3;
    /** How much deeper or thinner than it is on the whole it lies in one place and another, of that. */
    private static final double UNEVEN = 0.5;
    /** How many metres higher than it is a face that is wholly turned from the sun counts for, and by chance a spot. */
    private static final double TURNED = 200;
    private static final double CHANCED = 60;
    /** From how far from the equator on the sun is always to the one side, in degrees. */
    private static final double SIDED = 30;
    /** The most of both. */
    public static final double HIGHER = TURNED + CHANCED;
    private static final Exposed EXPOSED = new Exposed();

    /**
     * How many metres higher than it is a spot of the land counts for, when it is asked how deep snow lies there: more
     * than none where it faces, as {@code faces} says, away from the sun, and less where it faces it; and a little
     * either way by chance.
     */
    public double higher(final double across, final double along, final Spot faces) {
        return TURNED * Math.clamp(north / SIDED, -1, 1) * faces.along() - CHANCED * EXPOSED.chanced(across, along)
                / Exposed.CHANCED;
    }

    /**
     * Whether snow covers the ground at a spot that faces so much upward, of one, of a land as high as {@code high}
     * says, where it would lie {@code deep} centimetres deep on the level.
     */
    public boolean covers(final double across, final double along, final double deep, final double upward,
                          final DoubleBinaryOperator high) {
        final double steep = Math.toDegrees(Math.acos(Math.clamp(upward, 0, 1)));
        if (deep * (1 + UNEVEN) < COVERS || steep >= SHEDS + Exposed.MOST) {
            return false;
        }
        if (deep * (1 - UNEVEN) >= COVERS && steep <= KEEPS - Exposed.MOST) {
            return true;
        }
        final double chanced = EXPOSED.chanced(across, along);
        final double counts = steep <= KEEPS - Exposed.MOST ? steep : steep + chanced + EXPOSED.shaped(across, along,
                high);
        final double kept = Math.clamp((SHEDS - counts) / (SHEDS - KEEPS), 0, 1);
        return deep * (1 - UNEVEN * chanced / Exposed.CHANCED) * kept >= COVERS;
    }
}
