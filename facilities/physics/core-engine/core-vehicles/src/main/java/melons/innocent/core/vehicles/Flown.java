package melons.innocent.core.vehicles;

/**
 * How an aircraft is flown by whatever keeps it upright: how fast it is let go each way at the most, in metres a
 * second, and how far it leans for that.
 *
 * @param ahead  how fast ahead
 * @param back   and back
 * @param aside  and to either side
 * @param climbs how fast it climbs
 * @param sinks  and comes down
 * @param turns  how fast it turns about, in radians a second
 * @param leans  how far it leans at the most to go faster or slower, in radians
 * @param banks  how far it leans at the most, in a bend, no less than that
 * @param levels how high it goes from place to place, over where it set off, unless it is told otherwise, in metres
 * @param tops   and how high at the most
 */
public record Flown(double ahead, double back, double aside, double climbs, double sinks, double turns, double leans,
                    double banks, double levels, double tops) {

    /** Those of one of which nothing else is said. */
    private static final double LEVELS = 300;
    private static final double TOPS = 3_000;

    public Flown {
        if (!(ahead > 0 && back > 0 && aside > 0 && climbs > 0 && sinks > 0 && turns > 0 && leans > 0 && banks
                >= leans && banks < Math.PI / 2 && levels > 0 && tops >= levels)) {
            throw new IllegalArgumentException("what is flown goes every way: " + ahead + ", " + climbs + ", " + leans
                    + ", " + banks);
        }
    }

    /** What goes no higher than most. */
    public Flown(final double ahead, final double back, final double aside, final double climbs, final double sinks,
                 final double turns, final double leans, final double banks) {
        this(ahead, back, aside, climbs, sinks, turns, leans, banks, LEVELS, TOPS);
    }

    /** What leans as far whichever way it goes. */
    public Flown(final double ahead, final double back, final double aside, final double climbs, final double sinks,
                 final double turns, final double leans) {
        this(ahead, back, aside, climbs, sinks, turns, leans, leans);
    }
}
