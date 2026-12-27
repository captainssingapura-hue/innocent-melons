package melons.innocent.extended.rear;

import melons.innocent.parts.core.Part;

/**
 * What a platform holds an independent rear axle by, on the right: a body's floor by points of its own, a ladder frame
 * by a bracket for each.
 */
@FunctionalInterface
public interface Holds {

    /** What is held: the subframe's front mount and its back one, the spring's top and the damper's. */
    String FRONT_MOUNT = "subframe mount, front";
    String BACK_MOUNT = "subframe mount, back";
    String SPRING_TOP = "spring top";
    String DAMPER_TOP = "damper top";

    /** What holds {@code what}. */
    Hold at(String what);

    /**
     * A point of a part of the platform's.
     *
     * @param part  the part
     * @param point its point
     */
    record Hold(Part part, String point) {
    }
}
