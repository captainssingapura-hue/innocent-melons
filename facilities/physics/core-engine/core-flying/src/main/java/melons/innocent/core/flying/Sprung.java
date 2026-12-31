package melons.innocent.core.flying;

import melons.innocent.core.vehicles.Leg;

/**
 * A leg as the engine goes by it.
 *
 * @param leg   it, its wheel's middle from the aircraft's middle of mass
 * @param bears what it bears as the aircraft stands, in newtons
 */
public record Sprung(Leg leg, double bears) {

    /** Pressed further than it gives, it is so many times as stiff. */
    private static final double STOPS = 12;
    /** Of what would only just keep it from bouncing, how much holds it back as it goes in or out. */
    private static final double DAMPED = 0.45;
    private static final double G = 9.81;

    private double stiff() {
        return bears / leg.stands();
    }

    /** How hard it pushes, pressed {@code in} and going in so fast, in newtons. */
    double pushes(final double in, final double fast) {
        final double all = leg.stands() + leg.gives();
        final double hard = stiff() * (in + Math.max(0, in - all) * STOPS);
        return in <= 0 ? 0 : Math.max(0, hard + 2 * DAMPED * Math.sqrt(stiff() * bears / G) * fast);
    }
}
