package melons.innocent.sound.voices;

import melons.innocent.sound.core.Rate;

/**
 * A resonance: a filter of two poles that passes what is under its note, rings at it as sharply as its Q says, or
 * passes a band about it, by the state-variable form with its integrators trapezoidal, so it keeps its note and stays
 * steady at any. Its turns are worked out once, by the strict tangent; what it remembers between samples is two
 * numbers, kept by whoever runs it in a voice's memory, so the filter itself is a value.
 */
public final class Filter {

    private final double k;
    private final double a1;
    private final double a2;
    private final double a3;

    /** At {@code hertz}, as sharp as {@code q}, at {@code rate}; a note over 0.9 of half the rate is held there. */
    public Filter(final double hertz, final double q, final Rate rate) {
        if (!(hertz > 0 && q > 0)) {
            throw new IllegalArgumentException("a filter at some note, of some sharpness: " + hertz + " Hz, " + q);
        }
        final double g = StrictMath.tan(StrictMath.PI * Math.min(hertz, 0.45 * rate.samples()) / rate.samples());
        this.k = 1 / q;
        this.a1 = 1 / (1 + g * (g + k));
        this.a2 = g * a1;
        this.a3 = g * a2;
    }

    /** {@code x} through it, its memory at {@code slot} and the next of {@code memory}: what passes under its note. */
    public double low(final double x, final double[] memory, final int slot) {
        final double v3 = x - memory[slot + 1];
        final double v1 = a1 * memory[slot] + a2 * v3;
        final double v2 = memory[slot + 1] + a2 * memory[slot] + a3 * v3;
        memory[slot] = 2 * v1 - memory[slot];
        memory[slot + 1] = 2 * v2 - memory[slot + 1];
        return v2;
    }

    /** {@code x} through it, there: the band about its note, as strong at the note as what goes in. */
    public double band(final double x, final double[] memory, final int slot) {
        final double v3 = x - memory[slot + 1];
        final double v1 = a1 * memory[slot] + a2 * v3;
        final double v2 = memory[slot + 1] + a2 * memory[slot] + a3 * v3;
        memory[slot] = 2 * v1 - memory[slot];
        memory[slot + 1] = 2 * v2 - memory[slot + 1];
        return k * v1;
    }
}
