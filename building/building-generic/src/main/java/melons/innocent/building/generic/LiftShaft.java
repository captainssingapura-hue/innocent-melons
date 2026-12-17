package melons.innocent.building.generic;

/**
 * Room for lifts in a floor plan, the same on every storey: clear inside its walls, in centimetres. Its back and its
 * sides are the plan's own walls. Its front is not to be drawn: it is made with an opening before each lift, where and
 * as big as the lifts that fit there want it ({@link Raised}).
 *
 * @param name   what the lifts in it are called
 * @param across where its middle is, across
 * @param along  and along
 * @param turned how it is turned, in degrees, in whole quarter turns: its front is toward along where it is not
 * @param wide   how wide it is, as one stands before it
 * @param deep   how deep
 * @param wall   how thick its front wall is
 * @param cars   how many lifts are to be in it
 */
public record LiftShaft(String name, double across, double along, double turned, double wide, double deep, double wall,
                        int cars) {

    public LiftShaft {
        if (Math.abs(turned / 90 - Math.round(turned / 90)) > 1e-9) {
            throw new IllegalArgumentException("a shaft turned a whole number of quarter turns, not " + turned);
        }
    }

    /** Where ({@code x}, {@code z}), from its middle and toward its front, is in the plan. */
    double[] at(final double x, final double z) {
        final double cos = Math.round(Math.cos(Math.toRadians(turned)));
        final double sin = Math.round(Math.sin(Math.toRadians(turned)));
        return new double[] {across + cos * x + sin * z, along - sin * x + cos * z};
    }

    /** What it takes of a floor. */
    Box box() {
        final double[] one = at(-wide / 2, -deep / 2);
        final double[] other = at(wide / 2, deep / 2);
        return new Box(Math.min(one[0], other[0]), Math.min(one[1], other[1]), Math.max(one[0], other[0]),
                Math.max(one[1], other[1]));
    }

    /** A stretch of its front wall, from so far across it to so far. */
    FloorPlan.Wall front(final double from, final double to) {
        final double[] one = at(from, (deep + wall) / 2);
        final double[] other = at(to, (deep + wall) / 2);
        return new FloorPlan.Wall(one[0], one[1], other[0], other[1], wall, "lift shaft");
    }
}
