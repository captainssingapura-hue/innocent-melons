package melons.innocent.frame.truck;

/**
 * How a truck's engine is set in its frame and held there. In centimetres; every one chosen.
 *
 * @param crank   how high the crank's line is over the ground, over the front axle
 * @param rear    where its block's rear face is on that line, ahead of the front axle; behind it less than nought
 * @param tipped  how far it is tipped down behind, in degrees
 * @param rubber  how far round a mount's rubber is
 * @param high    how high that is
 * @param arm     how far round the arm from it is
 * @param foot    how far round what that is bolted to the engine by is, and how thick
 */
public record DieselSeat(double crank, double rear, double tipped, double rubber, double high, double arm, Foot foot) {

    /**
     * As low as its turbocharger lets it over the right rail, so that the clutch is under the cab's floor; its oil
     * pan is shallow over the front axle, and deep ahead of that.
     */
    public DieselSeat() {
        this(90, -48, 4, 4, 5, 2.3, new Foot(3.4, 1.8));
    }

    /**
     * What an arm is bolted by.
     *
     * @param round how far round it is
     * @param thick how thick
     */
    public record Foot(double round, double thick) {
    }
}
