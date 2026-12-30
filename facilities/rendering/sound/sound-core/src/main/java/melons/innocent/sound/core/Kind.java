package melons.innocent.sound.core;

/**
 * What kind of sound a part of the mix is, which a tuning weighs: a machine's engine, its rotors, the wind past it, its
 * tyres on the ground, its drivetrain's clicks and clunks, and the place it is heard in. More may come; a tuning that
 * does not say a kind leaves it as it is.
 */
public enum Kind {
    /** An engine: its firing, its pipes, its intake. */
    ENGINE,
    /** Rotors and propellers: their blades going by, and the air off them. */
    ROTORS,
    /** The air going past. */
    WIND,
    /** Tyres on the ground. */
    TYRES,
    /** Gears, the chain, the clutch. */
    DRIVETRAIN,
    /** What the place throws back. */
    PLACE
}
