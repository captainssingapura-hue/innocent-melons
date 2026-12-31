package melons.innocent.core.vehicles;

import java.util.List;
import java.util.stream.IntStream;

/**
 * How a wing bends up as it bears, as it is drawn: stiff to begin with, and from there on in short lengths, each turned
 * up a little beyond the one before. What the air does to it is worked out as if it did not.
 *
 * @param rises   how much higher its tip is as it bears the aircraft in level flight than as it stands, in metres
 * @param from    where along it that begins, as a share from its root: no nearer than what hangs under it
 * @param lengths in how many lengths it bends
 */
public record Bends(double rises, double from, int lengths) {

    /** What lies at the end of a length belongs to the next. */
    private static final double NEAR = 1e-9;

    public Bends {
        if (!(rises > 0 && from >= 0 && from < 1 && lengths > 0)) {
            throw new IllegalArgumentException("a wing bends up from somewhere on: " + rises + ", " + from + ", "
                    + lengths);
        }
    }

    /** Where its {@code k}th length begins, as a share from the wing's root; and, of one more than there are, its tip.
     * */
    public double starts(final int k) {
        return from + (1 - from) * k / lengths;
    }

    /** Which length what is so far out is on; less than nothing, what is before the first. */
    public int on(final double share) {
        return share < from ? -1 : Math.min(lengths - 1, (int) Math.floor((share - from) / (1 - from) * lengths
                + NEAR));
    }

    /**
     * How far each length is turned up beyond the one before it, in radians.
     *
     * @param wide  how far to the side the wing reaches from its root, in metres
     * @param bears how many times the aircraft's weight its wings bear
     */
    public List<Double> turns(final double wide, final double bears) {
        return IntStream.range(0, lengths).mapToObj(k -> slope(k, wide, bears) - (k == 0 ? 0 : slope(k - 1, wide,
                bears))).toList();
    }

    private double slope(final int k, final double wide, final double bears) {
        return Math.atan((high(k + 1) - high(k)) * bears / (wide * (1 - from) / lengths));
    }

    /** How high the beginning of a length is raised: ever more, the further out. */
    private double high(final int k) {
        return rises * k * k / lengths / lengths;
    }
}
