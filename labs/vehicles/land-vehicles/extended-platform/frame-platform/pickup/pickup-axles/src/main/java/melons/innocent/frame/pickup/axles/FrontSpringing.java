package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.SprungWheel;
import melons.innocent.extended.travel.Stops;
import melons.innocent.extended.travel.Tabled;
import melons.innocent.parts.forms.Shapes;

/**
 * How hard the light pickup's front springs push back: a coil round each damper, and the anti-roll bar between the
 * wheels, which is twisted as one goes higher than the other.
 */
final class FrontSpringing implements Springing {

    /** How far each way the travel is followed; where the stops are met. */
    private static final int REACH = 12;
    private static final int ROUND = 24;
    private static final Stops STOPS = new Stops(8, 11);

    private final SprungWheel wheel;
    private final Tabled link;
    private final double bar;

    /** The axle with {@code points}, each wheel pushed down with {@code standing} newtons as it stands. */
    FrontSpringing(final FrontPoints points, final double standing) {
        final FrontTravel travel = new FrontTravel(points);
        final double coil = 10 * new CoilOver(points, new Shapes(ROUND)).stiffness();
        this.wheel = new SprungWheel(new Tabled(up -> travel.at(up, 0).damper(), REACH),
                (own, shorter) -> own + coil * shorter, standing, STOPS);
        this.link = new Tabled(up -> travel.at(up, 0).lower().of(points.antiRollLink()).y(), REACH);
        this.bar = 10 * new AntiRollBar(points).made().stiffness();
    }

    @Override
    public Pushed at(final double left, final double right) {
        final double twisted = bar * (link.of(right) - link.of(left));
        return new Pushed(wheel.push(left) - twisted * link.grows(left),
                wheel.push(right) + twisted * link.grows(right));
    }
}
