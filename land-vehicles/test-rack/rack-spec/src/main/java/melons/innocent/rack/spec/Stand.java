package melons.innocent.rack.spec;

/**
 * One of the stands that hold a vehicle's frame, as figures, in centimetres: a column, and a riser that slides up out
 * of it with a jaw on top. How high the jaw goes is said over the wheel pans half way up, which is the vehicle's own
 * ground.
 *
 * @param least  the lowest its jaw takes hold
 * @param most   the highest
 * @param round  how far round its column is, from its middle
 * @param wall   how thick the column and the riser are
 * @param saddle the plate it stands on
 */
public record Stand(double least, double most, double round, double wall, Saddle saddle) {

    /**
     * How far the jaw is let down from the lowest it holds; its floor and its cheeks; how long it is along the
     * vehicle.
     */
    public static final double DROP = 12;
    public static final double FLOOR = 2;
    public static final double CHEEK = 1.2;
    public static final double CHEEK_HIGH = 5;
    public static final double LONG = 14;
    /** How much room is left between a jaw let down and its column; how far the riser stays in the column. */
    private static final double ROOM = 2;
    private static final double INTO = 15;

    public Stand {
        if (!(least > 0 && most > least && wall > 0 && round > 4 * wall)) {
            throw new IllegalArgumentException("a stand that goes from low to high: " + least + ", " + most);
        }
    }

    /** How far its jaw is let down from holding something {@code up} over the pans: as low as it goes. */
    public double down(final double up) {
        return up - least + DROP;
    }

    /** How long its column is, the vehicle's ground {@code standing} over the bed. */
    public double column(final double standing) {
        return standing + least - DROP - FLOOR - ROOM - saddle.thick();
    }

    /** How long its riser is. */
    public double riser() {
        return most - least + DROP + ROOM + INTO;
    }
}
