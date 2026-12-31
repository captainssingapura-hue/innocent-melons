package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Body;

/** What moves an aircraft through the air, while a tick of it is worked out, whatever that is. By one thread. */
interface Mover {

    /**
     * {@code body} pushed and turned by all of it for a step of {@code seconds}, its power from {@code supply}; run
     * down, where it {@code stands}. How many watts that took.
     */
    double pushed(Body body, Supply supply, boolean stands, double seconds);

    /** The aircraft {@code seconds} on, which was {@code was}, standing or not. */
    default Craft craft(final Craft was, final boolean stands, final double seconds) {
        return was;
    }

    /** What turns of it as it is now. */
    List<Spin> spins();

    /** What is kept in mind for whoever flies it. */
    Kept kept();

    /** Where what it is flown by is now. */
    Controls controls();
}
