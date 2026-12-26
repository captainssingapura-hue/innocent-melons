package melons.innocent.extended.coupling;

/**
 * How big a fifth wheel is: the plate a semitrailer lies on and turns on, its throat open to the back for the
 * trailer's pin to run in by. In centimetres.
 *
 * <p>As a maker draws its most sold one: 977 mm over the ears its rocking pins go through, 826 long, those pins 343
 * behind its front, its throat open 40 degrees. Its deck's thickness, its rim, where its ribs and its lugs are and how
 * steep its ramps are is taken off that maker's pictures, or chosen so that it weighs what is listed.
 *
 * @param over   how wide it is over its ears
 * @param ahead  how far its front is ahead of the pins it rocks on, and so of the trailer's pin
 * @param behind how far its ramps' ends are behind them
 * @param throat how far open its throat is, in degrees
 * @param deck   how thick its deck is
 * @param rim    how deep its rim and its ribs are under that
 * @param rib    how thick those are
 * @param slope  how steep its ramps are, in degrees
 * @param pivot  how far under its top the pins it rocks on are
 * @param round  how far round those are
 * @param inner  how far out the middle of its inner lugs is
 * @param outer  and of its outer
 */
public record FifthWheelSize(double over, double ahead, double behind, double throat, double deck, double rim,
                             double rib, double slope, double pivot, double round, double inner, double outer) {

    /** The most sold one's. */
    public FifthWheelSize() {
        this(97.7, 34.3, 48.3, 40, 1.5, 5, 1.3, 15, 5.5, 1.9, 31.7, 45.2);
    }

    /** How long it is. */
    public double length() {
        return ahead + behind;
    }
}
