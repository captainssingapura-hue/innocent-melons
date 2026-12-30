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
 * @param leans  how far it leans at the most, in radians
 */
public record Flown(double ahead, double back, double aside, double climbs, double sinks, double turns, double leans) {

    public Flown {
        if (!(ahead > 0 && back > 0 && aside > 0 && climbs > 0 && sinks > 0 && turns > 0 && leans > 0 && leans
                < Math.PI / 2)) {
            throw new IllegalArgumentException("what is flown goes every way: " + ahead + ", " + climbs + ", " + leans);
        }
    }
}
