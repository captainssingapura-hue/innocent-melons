package melons.innocent.frame.truck.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.Stops;
import melons.innocent.frame.axles.LeaningSprings;

/**
 * What one of a truck's driven rear axles does to its wheels apart from its air ({@link TandemAir}): it is clamped to a
 * stiff leaf each side, so as it leans it is twisted, and resists that as an anti-roll bar does; and its travel ends,
 * up on the rubber in its air springs and down with its dampers all out.
 */
final class TandemSpringing implements Springing {

    /** How hard it is to lean, in newton metres to the degree; and how many times a car's its stops are. Estimates. */
    private static final double LEANS = 12_000;
    private static final double HEAVIER = 4;
    private static final double METRE = 100;

    private final LeaningSprings stops;
    private final double track;

    /** That of the axle with {@code points}. */
    TandemSpringing(final TandemPoints points) {
        this.track = points.axle().track();
        this.stops = new LeaningSprings(points.seat().x() / (track / 2), new Stops(points.axle().up(),
                points.axle().down(), HEAVIER)::push);
    }

    @Override
    public Pushed at(final double left, final double right) {
        final Pushed ended = stops.at(left, right);
        final double lean = Math.toDegrees(Math.atan((right - left) / track));
        final double more = LEANS * lean / (track / METRE);
        return new Pushed(ended.left() - more, ended.right() + more);
    }
}
