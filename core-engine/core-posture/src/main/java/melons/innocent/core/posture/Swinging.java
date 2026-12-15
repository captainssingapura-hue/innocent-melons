package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * An arm left free: it swings with the gait, hangs in the air and trails on the jets, as the figure holds a free
 * arm. A walk offers each arm so, as its accompaniment.
 */
public record Swinging() implements Arm {

    @Override
    public Arm toward(final Arm next, final double share) {
        return share < 0.5 ? this : next;
    }

    @Override
    public Optional<Spot> at() {
        return Optional.empty();
    }
}
