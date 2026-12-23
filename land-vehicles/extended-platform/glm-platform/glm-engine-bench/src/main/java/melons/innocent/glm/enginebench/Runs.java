package melons.innocent.glm.enginebench;

import melons.innocent.glm.drive.Driven;
import melons.innocent.glm.drive.Driver;

/** An engine running in the vehicle it drives, and heard, until it is closed. */
interface Runs extends AutoCloseable {

    /** What it drives, as its instruments know it. */
    Driven driven();

    /** {@code seconds} on, driven as {@code driver} drives; heard as loud as {@code volume}, nought to one. */
    void on(Driver driver, double seconds, double volume);

    /** Turbocharged, or its turning parts made, as {@code now} says from now on, if it can be; going on as it was. */
    void fitted(EngineRun now);

    /** The vehicle, in a word or two. */
    String in();

    /** How much boost its turbocharger makes. */
    double boost();

    /** What it plays on. */
    String device();

    @Override
    void close();
}
