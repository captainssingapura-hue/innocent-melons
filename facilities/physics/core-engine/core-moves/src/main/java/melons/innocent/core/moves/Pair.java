package melons.innocent.core.moves;

/**
 * A pair of feet of a long body: held up by the surface under it, or over a gap by both its sides; hanging past an edge
 * while the rest of the body bears it; or falling, by free fall, until it comes down onto something.
 *
 * @param high how high it is
 * @param rest how far along the way the body faces its feet are from under it: nothing, where there is a surface under
 *             it; to the nearer side of the gap, where there is not
 * @param is   which of the three
 * @param up   how fast it goes up, less than nothing falling, in centimetres a second
 */
public record Pair(double high, double rest, Is is, double up) {

    /** What bears it. */
    public enum Is {
        HELD, HANGING, FALLING
    }

    /** One held so high, its feet so far from under it. */
    public Pair(final double high, final double rest) {
        this(high, rest, Is.HELD, 0);
    }

    /** The same so much higher. */
    Pair raised(final double by) {
        return new Pair(high + by, rest, is, up);
    }

    /** Whether it is held up by what is under it. */
    public boolean held() {
        return is == Is.HELD;
    }

    /** Whether it falls. */
    public boolean falling() {
        return is == Is.FALLING;
    }
}
