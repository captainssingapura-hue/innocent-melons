package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * An arm whose hand is held at a place, closed on something. The place is said against the chest, from the middle
 * of the line between the shoulders: to the body's right, up and ahead, in centimetres of its own size. Said so,
 * the hand rides every lean and stride of the body with nothing more worked out.
 *
 * @param at where the hand is, against the chest
 */
public record Holding(Spot at) implements Arm {

    @Override
    public Arm toward(final Arm next, final double share) {
        return next instanceof Holding held ? new Holding(at.plus(held.at.minus(at).times(share)))
                : share < 0.5 ? this : next;
    }
}
