package melons.innocent.sound.core;

/**
 * What kind of sound a part of the mix is, which a tuning weighs: a machine's engine, the wind past it, its tyres on
 * the ground, its drivetrain's clicks and clunks, and the place it is heard in. More may come; a tuning that does not
 * say a kind leaves it as it is.
 */
public enum Kind {
    /** An engine: its firing, its pipes, its intake. */
    ENGINE,
    /** The air going past. */
    WIND,
    /** Tyres on the ground. */
    TYRES,
    /** Gears, the chain, the clutch. */
    DRIVETRAIN,
    /** What the place throws back. */
    PLACE
}
