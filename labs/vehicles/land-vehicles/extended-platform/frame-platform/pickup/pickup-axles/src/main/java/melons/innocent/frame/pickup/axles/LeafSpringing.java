package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.Stops;
import melons.innocent.frame.axles.LeafTravel;
import melons.innocent.frame.axles.LeaningSprings;

/**
 * How hard a live axle's leaf springs push back: harder once the leaves have come flat.
 */
final class LeafSpringing implements Springing {

    /** How far down a wheel is with its damper all out. */
    private static final double DOWN = 11;
    /** How far up it is looked for that the leaves have come flat, and how finely. */
    private static final double MOST = 12;
    private static final double FINE = 0.05;

    private final Stops stops;
    private final double standing;
    private final double inward;
    private final double soft;
    private final double hard;
    private final double flat;

    /** The axle with {@code points}, each wheel pushed down with {@code standing} newtons as it stands. */
    LeafSpringing(final LeafPoints points, final double standing) {
        this.stops = new Stops(points.axle().free(), DOWN);
        this.standing = standing;
        this.inward = points.seat().x() / points.wheel().x();
        this.soft = 10 * points.spring().stiffness();
        this.hard = 10 * points.spring().stiffnessFlat();
        final LeafTravel travel = new LeafTravel(points);
        double up = 0;
        while (up < MOST && travel.at(up).spring().curve() > 0) {
            up += FINE;
        }
        this.flat = up;
    }

    @Override
    public Pushed at(final double left, final double right) {
        return new LeaningSprings(inward, this::push).at(left, right);
    }

    /** How hard one spring pushes, the axle {@code up} there. */
    private double push(final double up) {
        return standing + soft * Math.min(up, flat) + hard * Math.max(0, up - flat) + stops.push(up);
    }
}
