package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * What one arm of a body is doing: swinging free with whatever the legs do; swung to a place by a drill, as a
 * march has its arms; or its hand held at a place, closed on something. Which, is whichever movement wanted the
 * hand most ({@link Offers}).
 */
public sealed interface Arm permits Swinging, Swung, Holding {

    /** This arm, a share of the way to {@code next}. */
    Arm toward(Arm next, double share);

    /** Where its hand is said to be, against the chest; nothing, for an arm left to the figure. */
    Optional<Spot> at();
}
