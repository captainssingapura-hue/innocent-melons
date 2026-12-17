package melons.innocent.lifts.spec;

/**
 * A car's size, in centimetres.
 *
 * @param wide across, outside
 * @param deep from back to front, outside
 * @param high from its floor to its ceiling
 */
public record Car(double wide, double deep, double high) {

    /** How thick its walls are, its floor and its roof. */
    public static final double WALL = 4;
    public static final double FLOOR = 10;
    public static final double ROOF = 5;
    /** How deep a pit is under the lowest landing: for its floor, and some to spare. */
    public static final double PIT = 15;
}
