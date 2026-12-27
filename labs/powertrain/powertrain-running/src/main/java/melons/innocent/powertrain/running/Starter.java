package melons.innocent.powertrain.running;

/**
 * What an engine is started by.
 *
 * @param turns   how hard it turns the engine, in newton metres at the crank
 * @param catches how fast the engine must be turned to run by itself, in turns a minute
 * @param stalls  how fast it must turn to go on running
 */
public record Starter(double turns, double catches, double stalls) {

    public Starter {
        if (!(turns > 0 && stalls > 0 && catches > stalls)) {
            throw new IllegalArgumentException("one that turns it faster than it stalls: " + turns + ", " + catches
                    + ", " + stalls);
        }
    }

    /** A car's or a pickup's. */
    public Starter() {
        this(140, 260, 180);
    }
}
