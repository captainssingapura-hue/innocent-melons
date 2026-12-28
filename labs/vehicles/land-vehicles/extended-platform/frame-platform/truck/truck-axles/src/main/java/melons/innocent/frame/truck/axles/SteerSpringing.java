package melons.innocent.frame.truck.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.Stops;
import melons.innocent.frame.axles.LeaningSprings;

/**
 * How hard a truck's front axle's leaf springs push back, as stiff as their leaves make them. It has no anti-roll bar.
 */
final class SteerSpringing implements Springing {

    /** How far down a wheel is with its damper all out; and how many times a car's its stops are. Estimates. */
    private static final double DOWN = 9;
    private static final double HEAVIER = 4;

    private final LeaningSprings springs;

    /** The axle with {@code points}, each wheel pushed down with {@code standing} newtons as it stands. */
    SteerSpringing(final SteerPoints points, final double standing) {
        final Stops stops = new Stops(points.axle().free(), DOWN, HEAVIER);
        final double stiff = 10 * points.spring().stiffness();
        this.springs = new LeaningSprings(points.seat().x() / points.wheel().x(),
                up -> standing + stiff * up + stops.push(up));
    }

    @Override
    public Pushed at(final double left, final double right) {
        return springs.at(left, right);
    }
}
