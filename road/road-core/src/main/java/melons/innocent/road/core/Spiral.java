package melons.innocent.road.core;

/**
 * A road's bend changed, from a lower curvature to a higher: eased from a straight into a curve, or from one curve into
 * another. It changes evenly along, so the road's line is a clothoid. Its length is the one over which the push
 * sideways at the road's speed grows no faster than {@link #JERK}.
 *
 * @param lower  the curvature bending more to the left
 * @param higher the curvature bending more to the right
 */
public record Spiral(Curvature lower, Curvature higher) implements RoadTransition<Curvature> {

    private static final Transitions TRANSITIONS = Transitions.INSTANCE;
    /** How fast the push sideways may grow, in metres a second squared each second. */
    private static final double JERK = 0.5;
    private static final double METRE = 100;

    public Spiral {
        TRANSITIONS.ordered(lower, higher);
    }

    @Override
    public Curvature at(final double along) {
        return new Curvature(lower.value() + (higher.value() - lower.value()) * TRANSITIONS.along(along));
    }

    @Override
    public double length(final Design design) {
        final double v = design.metresASecond();
        return METRE * v * v * v * METRE * (higher.value() - lower.value()) / JERK;
    }
}
