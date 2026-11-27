package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * An arm swung by a drill: its hand where the march has it at this moment of the stride, forward as the other
 * leg comes forward and back again. The place is said against the chest, from the middle of the line between
 * the shoulders: to the body's right, up and ahead, in centimetres of its own size. A hand that is empty, and
 * goes where the march sends it.
 *
 * @param place where the hand is, against the chest
 */
public record Swung(Spot place) implements Arm {

    @Override
    public Arm toward(final Arm next, final double share) {
        return next instanceof Swung swung ? new Swung(place.plus(swung.place.minus(place).times(share)))
                : share < 0.5 ? this : next;
    }

    @Override
    public Optional<Spot> at() {
        return Optional.of(place);
    }
}
