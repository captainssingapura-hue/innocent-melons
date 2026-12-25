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

    /** As high as its oil pan, deep in front, needs to be over the front axle when that is up against its stops. */
    public DieselSeat() {
        this(106, -48, 4, 4, 5, 2.3, new Foot(3.4, 1.8));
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
