package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * What is in a picture's view: all that lies ahead of the eye and between the picture's four sides, however far off,
 * whether or not anything stands before it. It reaches a metre past each side, for what sways or is told in rounded
 * numbers. A box that crosses a side is partly in it, and so may be one just past a corner of the picture.
 *
 * @param eye    where it is seen from
 * @param right  the way across the picture, one long, as the two that follow are, each square to the others
 * @param up     the way up it
 * @param ahead  the way looked
 * @param across how far aside the picture's side edges are for each centimetre ahead
 * @param above  how far up or down its top and bottom edges are for each centimetre ahead
 */
public record InView(Spot eye, Spot right, Spot up, Spot ahead, double across, double above) implements Region {

    /** How far past the picture's sides it reaches, centimetres. */
    private static final double PAST = 100;

    public InView {
        if (!(across > 0 && above > 0)) {
            throw new IllegalArgumentException("a picture is some way across and some way up: " + across + " by "
                    + above);
        }
    }

    @Override
    public Lying lying(final Bounds box) {
        final Spot middle = box.middle().minus(eye);
        final Spot half = box.most().minus(box.least()).times(0.5);
        final Lying forward = side(ahead, middle, half);
        final Lying sideways = both(side(ahead.times(across).plus(right).unit(), middle, half),
                side(ahead.times(across).minus(right).unit(), middle, half));
        final Lying upward = both(side(ahead.times(above).plus(up).unit(), middle, half),
                side(ahead.times(above).minus(up).unit(), middle, half));
        return both(forward, both(sideways, upward));
    }

    /** How a box lies to one side of the view, a plane through the eye that has the view on its {@code inward} side. */
    private Lying side(final Spot inward, final Spot middle, final Spot half) {
        final double off = inward.dot(middle) + PAST;
        final double reach = Math.abs(inward.across()) * half.across() + Math.abs(inward.up()) * half.up()
                + Math.abs(inward.along()) * half.along();
        if (off + reach < 0) {
            return Lying.OUT;
        }
        return off - reach >= 0 ? Lying.WHOLLY : Lying.PARTLY;
    }

    /** How it lies to two sides at once: out, if out of either; wholly in, only if so to both. */
    private Lying both(final Lying one, final Lying other) {
        if (one == Lying.OUT || other == Lying.OUT) {
            return Lying.OUT;
        }
        return one == Lying.WHOLLY && other == Lying.WHOLLY ? Lying.WHOLLY : Lying.PARTLY;
    }
}
