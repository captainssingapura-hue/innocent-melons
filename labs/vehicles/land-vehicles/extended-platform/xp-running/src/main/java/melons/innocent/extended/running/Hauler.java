package melons.innocent.extended.running;

/**
 * A vehicle that carries or draws something, as the test stand puts it behind an engine and a gearbox.
 *
 * @param empty it with nothing to haul but itself and whoever drives it
 * @param laden it as full as it may be
 */
public record Hauler(Vehicle empty, Vehicle laden) {

    /** It, {@code full} or not. */
    public Vehicle vehicle(final boolean full) {
        return full ? laden : empty;
    }
}
