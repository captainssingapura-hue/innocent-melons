package melons.innocent.core.moves;

import melons.innocent.core.subworld.Pacing;

/**
 * A long body on two pairs of feet, one under its front and one under its rear, and what it manages of itself.
 *
 * @param limits what each pair of its feet manages: how high it steps, how wide a gap it crosses, how steep a slope
 * @param span   how far apart the two pairs are, in centimetres
 * @param nose   how far the body reaches past each pair
 */
public record Long(Limits limits, double span, double nose) {

    private static final double WIDE = 45;
    private static final double TALL = 65;
    private static final double STEPS = 22;
    private static final double GAP = 45;
    private static final double STEEPEST = 35;
    private static final double FOOT = 8;
    private static final double REACH = 25;
    private static final double SPAN = 70;
    private static final double NOSE = 15;

    /** A robot on four legs, a metre long at full size, and {@code size} of that: it climbs nothing. */
    public Long(final double size) {
        this(new Limits(new Pacing.Figure(WIDE * size, TALL * size, STEPS * size), 0, GAP * size,
                Math.tan(Math.toRadians(STEEPEST)), new Stance(FOOT * size, REACH * size)), SPAN * size, NOSE * size);
    }
}
