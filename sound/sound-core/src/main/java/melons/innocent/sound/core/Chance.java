package melons.innocent.sound.core;

/**
 * Chance, as a sound has it: drawn from a seed and where it is asked (the step's number, the sample within it, and
 * which of a voice's chances), never from a clock or from what was drawn before; so a pop falls on the same sample
 * every time the same run is played, however its steps are grouped. Each draw mixes the three into one number by the
 * splitmix64 finaliser, in whole numbers alone, the same on every machine.
 *
 * @param seed what tells one voice's chances from another's
 */
public record Chance(long seed) {

    private static final long GOLDEN = 0x9E3779B97F4A7C15L;
    private static final long FIRST = 0xBF58476D1CE4E5B9L;
    private static final long SECOND = 0x94D049BB133111EBL;
    private static final long SAMPLE = 0xD6E8FEB86659FD93L;
    private static final long STREAM = 0xA0761D6478BD642FL;
    private static final double UNIT = 0x1.0p-53;

    /** A number from nought to under one, at step {@code step}, sample {@code at} of it, chance {@code stream}. */
    public double unit(final long step, final int at, final int stream) {
        long z = seed + GOLDEN * (step + 1) + SAMPLE * (at + 1) + STREAM * (stream + 1);
        z = (z ^ z >>> 30) * FIRST;
        z = (z ^ z >>> 27) * SECOND;
        z = z ^ z >>> 31;
        return (z >>> 11) * UNIT;
    }

    /** A number from minus one to under one, there. */
    public double signed(final long step, final int at, final int stream) {
        return 2 * unit(step, at, stream) - 1;
    }
}
