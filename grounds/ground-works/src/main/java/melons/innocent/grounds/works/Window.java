package melons.innocent.grounds.works;

import melons.innocent.core.motion.Spot;

/**
 * Something in a window of its own that is open while a base is walked, and is told where whoever walks it is: a map of
 * it, say. The walk knows nothing else of it.
 */
public interface Window {

    /** To be opened, on JavaFX's thread. */
    void shown();

    /** To be closed, on JavaFX's thread. */
    void hidden();

    /**
     * Told at every step, on the thread that steps the walk: the simulation's, where it has one of its own.
     *
     * @param feet where the figure is, in the land's frame, in centimetres
     * @param on   how high what is under it is, there
     * @param yaw  which way it faces, in degrees round from along toward across
     */
    void told(Spot feet, double on, double yaw);
}
