package melons.innocent.powertrain.running;

/**
 * An engine at a moment, whatever it turns.
 *
 * @param revs  how fast it turns, in turns a minute
 * @param fires whether it runs by itself
 * @param open  how far its throttle is, a little behind the pedal
 * @param cut   how much longer the limiter keeps the fuel off, in seconds
 * @param fuel  the throttle as its cylinders get it: less while a gear is changed, none at the limiter
 * @param works how hard it works against what it turns, a share of the most it could at those revs
 */
public record EngineNow(double revs, boolean fires, double open, double cut, double fuel, double works) {

    /** Stopped. */
    public EngineNow() {
        this(0, false, 0, 0, 0, 0);
    }
}
