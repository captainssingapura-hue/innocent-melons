package melons.innocent.core.index;

/**
 * A part of the tick, from one share of it to another, nothing being its start and one its end; a thing at rest is
 * there all the while, from before the tick began to after it ends. Two parts that only touch, at one instant, are
 * taken to overlap, so nothing that meets at an instant is left out.
 *
 * @param from where in the tick it begins
 * @param to   where it ends
 */
public record While(double from, double to) {

    public While {
        if (!(from <= to)) {
            throw new IllegalArgumentException("a part of the tick not ending before it begins: " + from + ", " + to);
        }
    }

    /** All the while: before the tick, through it and after it, as a thing at rest is there. */
    public While() {
        this(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /** The whole tick. */
    public While(final boolean whole) {
        this(0, 1);
    }

    /** Whether it and {@code other} overlap, or meet at an instant. */
    public boolean overlaps(final While other) {
        return from <= other.to && other.from <= to;
    }
}
