package melons.innocent.sound.voices;

import melons.innocent.sound.core.Rate;

/**
 * How the gas a cylinder lets go comes, from when its valves open: up to its most at a third of the way and slowly
 * off again. Turning slowly it is let go for longer, but what is squeezed behind the valves bursts out as soon as
 * they are off their seats, so it is never later at its most than {@link #FRONT}: a front that is heard as a beat,
 * where a slow swell would only be felt. Rough gas comes with it, hissing on for half as long again; the slower it
 * goes the less.
 *
 * <p>Claude's figures, set by eye on its spectrum.
 *
 * @param rate how many samples to a second
 */
record Gushing(Rate rate) {

    /** The latest it is at its most, in seconds. */
    private static final double FRONT = 0.0012;
    private static final double MOST = 1.0 / 3;
    /** How much rough gas comes with it, against itself, and how long it lasts at most to have all of that. */
    private static final double ROUGH = 0.8;
    private static final double QUICK = 0.006;
    /** How much with what a diesel's brake lets out, its way so narrow that it goes as fast as sound. */
    private static final double HISSING = 2;

    /** How strong it is {@code x} of its way through, {@code width} samples long: one at its most. */
    double gush(final double x, final int width) {
        if (x >= 1) {
            return 0;
        }
        final double front = Math.min(MOST, FRONT * rate.samples() / width);
        final double at = front == MOST ? x : x < front ? x / front * MOST
                : MOST + (x - front) / (1 - front) * (1 - MOST);
        return 6.75 * at * (1 - at) * (1 - at);
    }

    /** How strong what is rough of it is there, braked or not. */
    double rough(final double x, final int width, final boolean braked) {
        final double fading = (1.5 - x) / 1.5;
        return (braked ? HISSING : ROUGH * Math.min(1, QUICK * rate.samples() / width)) * fading * fading;
    }
}
