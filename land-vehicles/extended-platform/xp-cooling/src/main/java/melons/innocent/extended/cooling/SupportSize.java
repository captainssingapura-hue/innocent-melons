package melons.innocent.extended.cooling;

/**
 * How big what holds a radiator up is, in centimetres.
 *
 * @param rubber  how high the rubber under each of its feet is
 * @param round   and how far round
 * @param bar     how thick its two bars are that hold the radiator's pins
 * @param deep    how deep all of it is
 * @param upright how thick the two between those are
 * @param out     and how far out from its middle those are
 */
public record SupportSize(double rubber, double round, double bar, double deep, double upright, double out) {

    /** The rubbers round the radiator's pins: how round, how high. */
    static final double SMALL = 1.4;
    static final double SMALL_HIGH = 1.7;
    /** What is left between two that meet. */
    static final double GAP = 0.03;

    /** How far over what it stands on the bottom of its lower bar is, where that stands on its rubbers. */
    double low() {
        return rubber + 2 * GAP;
    }

    /** And how far over that the bottom of a radiator in it is. */
    public double under() {
        return low() + bar + SMALL_HIGH + 2 * GAP;
    }
}
