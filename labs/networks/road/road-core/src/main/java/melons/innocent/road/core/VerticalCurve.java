package melons.innocent.road.core;

/**
 * A road's grade changed, from a lower to a higher: over a crest, through a sag, onto a bridge's deck. Its grade
 * changes evenly along, so the road's height follows a parabola. Its length is the grade's change times the rate the
 * speed's stopping sight distance asks for, over a crest or through a sag; never shorter than 0.6 metres for each
 * km/h. Which it is the seam it lies at says, the same whichever way the road is gone along: where the grade after is
 * the higher, a sag.
 *
 * @param lower the grade falling more
 * @param higher the grade rising more
 */
public record VerticalCurve(Grade lower, Grade higher) implements RoadTransition<Grade> {

    private static final Transitions TRANSITIONS = Transitions.INSTANCE;
    private static final double SHORTEST = 0.6;
    private static final double METRE = 100;

    public VerticalCurve {
        TRANSITIONS.ordered(lower, higher);
    }

    @Override
    public Grade at(final double along) {
        return new Grade(lower.percent() + (higher.percent() - lower.percent()) * TRANSITIONS.along(along));
    }

    /** Its length whether it is a crest or a sag: the longer. */
    @Override
    public double length(final Design design) {
        return Math.max(crest(design), sag(design));
    }

    /** Its length over a crest, in centimetres: to see over it. */
    public double crest(final Design design) {
        final double sight = design.sight() / METRE;
        return asLong(design, sight * sight / 658);
    }

    /** Its length through a sag, in centimetres: for headlights to reach along it. */
    public double sag(final Design design) {
        final double sight = design.sight() / METRE;
        return asLong(design, sight * sight / (120 + 3.5 * sight));
    }

    /** So many metres for each percent the grade changes. */
    private double asLong(final Design design, final double rate) {
        return METRE * Math.max(rate * (higher.percent() - lower.percent()), SHORTEST * design.speed());
    }
}
