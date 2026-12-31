package melons.innocent.grounds.roads.finding;

/**
 * How much earth is moved for a road where it does not lie on the land as that is.
 *
 * @param banked how high over the land it is banked up at most, before a bridge carries it, in metres
 * @param gentle how far out its sides may go, in metres, before they are made steeper: as much as twenty for a road,
 *               and next to nothing for a path, that is hewn into a slope and stands on a wall
 */
public record Moved(double banked, double gentle) {

    private static final double GENTLE = 20;

    /** As for any road. */
    public Moved() {
        this(Divided.BANKED, GENTLE);
    }

    /** Banked up so high, and its sides as gentle as those of any road. */
    public Moved(final double banked) {
        this(banked, GENTLE);
    }
}
