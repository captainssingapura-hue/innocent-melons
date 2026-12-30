package melons.innocent.core.flying;

/**
 * How a leg is just now.
 *
 * @param in    how far it is pressed in, in metres
 * @param round how far its wheel has gone round
 * @param turns how fast that turns, in radians a second
 * @param steered how far its wheel is steered to the right, in radians
 */
public record Rolls(double in, double round, double turns, double steered) {

    /** Nothing on it, and its wheel still. */
    public Rolls() {
        this(0, 0, 0, 0);
    }
}
