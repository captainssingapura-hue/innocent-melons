package com.example.fxsuite.vulkan.bench;

/**
 * How a walk's run is stepped beside its pictures: on a thread of its own, a tick at a time by the wall clock
 * ({@link Ticker}), unless {@code -Dbench.threads=one} says on the pictures' own thread, as many steps before each
 * picture as the time since the last has earned ({@link OneThread}), as a walk always was.
 */
interface Simulating extends AutoCloseable {

    /** The simulation's name for its task among the walk's gauges. */
    String TASK = "The simulation";

    /** Begun, just before the first picture. */
    void begun();

    /**
     * The run held still for a picture, {@code seconds} after the one before began: on one thread, the steps those
     * have earned taken first. How far on its next step is, for drawing between its last two.
     */
    double held(double seconds);

    /**
     * The run stopped where it is, no step of it taken, or let go on from there as if no time had gone by meanwhile.
     */
    void paused(boolean paused);

    /** What holds the run still for a picture, and lets it go. */
    Held hold();

    /** One step taken while it is paused. */
    void once();

    /** Whether the run is over. */
    boolean over();

    /** Whatever the simulation's own thread failed by, thrown here, so a walk that fails stops loudly. */
    void checked();

    /** Ended, and its thread waited for. */
    @Override
    void close();
}
