package melons.innocent.powertrain.running;

/**
 * An engine keeping itself going through a step, whatever it turns: started by its starter, held at its idle, its fuel
 * following the pedal, and cut off at its limit. Changed as the step goes on; made afresh for each and never shared.
 */
public final class Fuelling {

    /** How fast the throttle follows the pedal, a share a second. */
    private static final double FOLLOWS = 6;
    /** How hard the engine is held at its idle, in newton metres for each turn a minute it is short of it. */
    private static final double IDLES = 3;
    private static final double AT_MOST = 0.4;
    /** How long the limiter keeps the fuel off. */
    private static final double CUT = 0.05;

    private final Motor motor;
    private boolean fires;
    private double open;
    private double cut;
    private double fuel;

    /** {@code motor}, from how it {@code was}. */
    public Fuelling(final Motor motor, final EngineNow was) {
        this.motor = motor;
        this.fires = was.fires();
        this.open = was.open();
        this.cut = was.cut();
    }

    /** {@code seconds} on, the pedal {@code down}. */
    public void followed(final double down, final double seconds) {
        cut = Math.max(0, cut - seconds);
        open += Math.clamp(down - open, -FOLLOWS * seconds, FOLLOWS * seconds);
    }

    /**
     * What it turns its own crank with at {@code revs}, in newton metres: turned by its starter until it catches, where
     * it is {@code on} and out of gear; given {@code let} of what the pedal asks, and {@code eased} of that.
     */
    public double pull(final boolean on, final boolean out, final double revs, final double let, final double eased) {
        fires = on && (fires ? revs > motor.starter().stalls() : revs > motor.starter().catches());
        if (!fires) {
            fuel = 0;
            final double starter = on && out ? motor.starter().turns() : 0;
            return starter - (revs > 0 ? motor.drag(revs) : Math.min(starter, motor.drag(0)));
        }
        if (revs >= motor.limit()) {
            cut = CUT;
        }
        fuel = cut > 0 ? 0 : let * motor.fuel(open) * eased;
        final double idling = motor.drag(revs) + IDLES * (motor.idle() - revs);
        return motor.made(fuel, revs) + motor.held(fuel, revs) / motor.drag(revs)
                * Math.clamp(idling, 0, AT_MOST * motor.pulling().most());
    }

    /** Whether it runs by itself. */
    public boolean fires() {
        return fires;
    }

    /** Whether its throttle is shut. */
    public boolean shut() {
        return open <= 0;
    }

    /** It now, turning at {@code revs} and working {@code works}. */
    public EngineNow now(final double revs, final double works) {
        return new EngineNow(revs, fires, open, cut, fuel, works);
    }
}
