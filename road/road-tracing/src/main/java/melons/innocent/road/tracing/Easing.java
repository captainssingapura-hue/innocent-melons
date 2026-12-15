package melons.innocent.road.tracing;

/** How long a road takes to go from one curvature to another, for a centimetre each: as its rules ease it. */
@FunctionalInterface
public interface Easing {

    /** How long, in centimetres, centred where the one is to change to the other. */
    double length(double before, double after);
}
