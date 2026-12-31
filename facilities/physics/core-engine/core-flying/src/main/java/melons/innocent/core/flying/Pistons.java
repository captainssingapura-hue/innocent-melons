package melons.innocent.core.flying;

import melons.innocent.core.air.Air;
import melons.innocent.core.vehicles.Piston;

/**
 * An engine with pistons at a moment, turning a propeller straight: there with its power as soon as it is asked for
 * that, and with the less the thinner the air it breathes.
 *
 * @param by    what it is
 * @param on    whether it is to run
 * @param gives how much is taken of it, in watts
 * @param fuel  how much fuel there is, in kilograms
 * @param thin  how much of what it could give by the sea it can in the air it is in
 */
public record Pistons(Piston by, boolean on, double gives, double fuel, double thin) implements Supply {

    /** How much fuel it burns a second only to run, and for each watt it gives. */
    private static final double IDLES = 0.0014;
    private static final double BURNS = 7.6e-8;
    /** What it takes to turn itself, which is no less in thin air, of all it gives by the sea. */
    private static final double DRAGS = 0.13;

    /** It running, with a full tank. */
    public Pistons(final Piston by) {
        this(by, true, 0, by.fuel(), 1);
    }

    @Override
    public Pistons in(final Air air) {
        return new Pistons(by, on, gives, fuel, Math.clamp((1 + DRAGS) * air.thick() / Air.USUAL - DRAGS, 0, 1));
    }

    @Override
    public Pistons switched(final Switched told) {
        final boolean to = told.on() && !told.failed().contains(0);
        return to == on ? this : new Pistons(by, to, gives, fuel, thin);
    }

    /** Whether it runs. */
    public boolean runs() {
        return on && fuel > 0;
    }

    /** How hard it works, of all it can. */
    public double works() {
        return Math.clamp(gives / by.watts(), 0, 1);
    }

    /** How much fuel it burns a second, in kilograms. */
    public double burns() {
        return runs() ? IDLES + BURNS * gives : 0;
    }

    @Override
    public double most() {
        return runs() ? thin * by.watts() : 0;
    }

    @Override
    public double steady() {
        return most();
    }

    @Override
    public Pistons given(final double watts, final double seconds) {
        return new Pistons(by, on, watts, Math.max(0, fuel - burns() * seconds), thin);
    }
}
