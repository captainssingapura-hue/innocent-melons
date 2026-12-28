package melons.innocent.core.driving;

import melons.innocent.core.step.Situated;

/**
 * The state of a machine as any driving engine is handed it: what every engine shares of it, its drivetrain and the
 * world's facts at it. Each engine's own state says this and what more it keeps, and what is round the machine that it
 * goes by.
 */
public interface Driven extends Situated<Machine> {

    /** Where it is, which way it heads, how fast it goes and how far it has rolled. */
    Going going();

    /** How the road it is on lies where it is. */
    Lie lie();

    /** Its drivetrain, as it is. */
    Drive drive();

    /** The world's facts at it. */
    Facts facts();
}
