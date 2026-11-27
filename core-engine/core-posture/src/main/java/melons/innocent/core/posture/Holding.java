package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * An arm whose hand is held at a place, closed on something. The place is said against the chest, from the middle
 * of the line between the shoulders: to the body's right, up and ahead, in centimetres of its own size. Said so,
 * the hand rides every lean and stride of the body with nothing more worked out.
 *
 * @param place where the hand is, against the chest
 */
public record Holding(Spot place) implements Arm {

    @Override
    public Arm toward(final Arm next, final double share) {
        return next instanceof Holding held ? new Holding(place.plus(held.place.minus(place).times(share)))
                : share < 0.5 ? this : next;
    }

    @Override
    public Optional<Spot> at() {
        return Optional.of(place);
    }
}
