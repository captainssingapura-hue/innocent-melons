package melons.innocent.powertrain.alone;

import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;

/**
 * An engine's pipes as the sound engine hears them. Claude's estimates, the same for every one: how fast sound goes in
 * the gas, 500 m/s in the hot pipes and 420 in the cooler, and how much each pipe's ends throw back.
 *
 * @param pipes how long and how wide they are
 */
public record Plumbing(Pipes pipes) {

    private static final double METRE = 100;
    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;

    /** A hot pipe from a cylinder's valves to where they all meet, {@code length} centimetres. */
    public Tube hot(final double length) {
        return new Tube(length / METRE, HOT, 0.9, -0.5, 0.6);
    }

    /** What they meet in, with nothing packed in it. */
    public Silencer silencer() {
        return silencer(Double.POSITIVE_INFINITY);
    }

    /** What they meet in, its packing soaking up what is over {@code dulls} hertz. */
    public Silencer silencer(final double dulls) {
        return new Silencer(pipes.room(), pipes.neck(), pipes.after() / METRE, WARM, 1.2, dulls);
    }

    /** From there out to the open air. */
    public Tube tail() {
        return new Tube(pipes.tail() / METRE, WARM, -0.4, -0.85, 0.5);
    }

    /** What it breathes in through. */
    public Tube intake() {
        return new Tube(pipes.intake() / METRE, AIR, 0.9, -0.85, 0.6);
    }
}
