package melons.innocent.frame.axles;

/**
 * How big a live axle's housing is, in centimetres. The case's cover and its nose are as much bigger than the light
 * pickup's as the case is.
 *
 * @param round   how far round its case is, the crown wheel in it
 * @param side    how far out the case's sides are
 * @param socket  how far out the tubes' sockets reach
 * @param pinion  how far under its middle its pinion is
 * @param nose    how far ahead the propeller shaft is bolted to it
 * @param tube    how far round its tubes are
 * @param wall    how thick their walls are
 * @param flange  how far round the flanges at their ends are
 * @param perch   how far over its middle the springs stand on it
 * @param pad     how long the pads they stand on are
 * @param padWide how wide those are
 * @param lug     how far apart the cheeks its dampers are hinged between are
 * @param tipped  how far its nose is tipped up toward the gearbox, in degrees
 */
public record Housing(double round, double side, double socket, double pinion, double nose, double tube, double wall,
               double flange, double perch, double pad, double padWide, double lug, double tipped) {

    /** How round the light pickup's case is. */
    private static final double LIGHT = 13;

    /** The light pickup's, every size chosen. */
    public Housing() {
        this(LIGHT, 8, 15, 3.8, 32, 4.2, 0.8, 5.8, 4.8, 14, 7.6, 4.8, 3);
    }

    /** How many times as big as the light pickup's its case is. */
    public double big() {
        return round / LIGHT;
    }
}
