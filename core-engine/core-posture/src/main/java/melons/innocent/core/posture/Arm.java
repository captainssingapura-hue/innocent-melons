package melons.innocent.core.posture;

/**
 * What one arm of a body is doing: swinging free with whatever the legs do, or its hand held at a place. Which,
 * is whichever movement wanted the hand most ({@link Offers}).
 */
public sealed interface Arm permits Swinging, Holding {

    /** This arm, a share of the way to {@code next}. */
    Arm toward(Arm next, double share);
}
