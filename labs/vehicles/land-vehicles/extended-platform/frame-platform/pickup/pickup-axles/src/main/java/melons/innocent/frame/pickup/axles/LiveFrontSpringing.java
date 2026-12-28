package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.Stops;
import melons.innocent.extended.travel.Tabled;
import melons.innocent.frame.axles.LeaningSprings;
import melons.innocent.parts.forms.Shapes;

/**
 * How hard a live front axle's coils push back, and its anti-roll bar, which is twisted as the axle leans.
 */
final class LiveFrontSpringing implements Springing {

    /** How far down a wheel is with its damper all out. */
    private static final double DOWN = 14;
    /** How far each way the travel is followed. */
    private static final int REACH = 12;
    private static final int ROUND = 24;

    private final LeaningSprings springs;
    private final double bar;

    /** The axle with {@code points}, each wheel pushed down with {@code standing} newtons as it stands. */
    LiveFrontSpringing(final LiveFrontPoints points, final double standing) {
        final LiveFrontTravel travel = new LiveFrontTravel(points);
        final Tabled coil = new Tabled(up -> points.coil().minus(travel.axle(up, up).of(points.seat())).length(),
                REACH);
        final double stiff = 10 * new LiveFrontSprings(points, new Shapes(ROUND)).stiffness();
        final Stops stops = new Stops(points.axle().free(), DOWN);
        this.springs = new LeaningSprings(points.seat().x() / points.wheel().x(),
                up -> Math.max(0, standing + stiff * (coil.of(0) - coil.of(up))) + stops.push(up));
        final RollBar made = new LiveFrontBar(points).made();
        final double inward = made.end().x() / points.wheel().x();
        this.bar = 10 * made.stiffness() * inward * inward;
    }

    @Override
    public Pushed at(final double left, final double right) {
        final Pushed coils = springs.at(left, right);
        final double twisted = bar * (right - left);
        return new Pushed(coils.left() - twisted, coils.right() + twisted);
    }
}
