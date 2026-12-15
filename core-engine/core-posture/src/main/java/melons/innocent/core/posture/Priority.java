package melons.innocent.core.posture;

/**
 * How much a movement wants a part of the body it moves, lowest first. Of the movements offering a part, the one
 * that wants it most has it.
 */
public enum Priority {

    /** Settling and breathing, offered to every part. */
    AT_REST,

    /** A by-product of a movement that is for other parts: a walk's arm swing. */
    ACCOMPANYING,

    /** What the movement is for: a walk's legs, a sword's hand. */
    PURPOSED,

    /** What physics does to the body: struck, falling. */
    FORCED
}
