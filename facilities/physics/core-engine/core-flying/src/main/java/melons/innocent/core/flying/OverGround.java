package melons.innocent.core.flying;

import melons.innocent.core.motion.Spot;

/** What is made of how an aircraft is asked to go over the ground: one way of helping whoever flies it. */
public interface OverGround {

    /** How it is to go faster or slower for that, level, in metres a second each second. */
    Spot hurries(Moment now, Asked asked);

    /** Whether what the air holds it back with is made up for, so that it goes on by itself. */
    default boolean goesOn() {
        return true;
    }

    /** What of all that is kept in mind it keeps, {@code seconds} on. */
    Kept keeps(Moment now, Asked asked, double seconds);
}
