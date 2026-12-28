package melons.innocent.core.offroad;

/**
 * What of a vehicle helps whoever drives it, each to be had or not: it changes nothing of how tyres hold.
 *
 * @param brakes whether its brakes are eased before a wheel locks
 * @param wheels whether a wheel that spins is held back
 */
public record Helped(boolean brakes, boolean wheels) {

    /** Both. */
    public Helped() {
        this(true, true);
    }
}
