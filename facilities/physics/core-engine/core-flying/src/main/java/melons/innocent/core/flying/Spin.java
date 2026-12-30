package melons.innocent.core.flying;

/**
 * One of an aircraft's rotors at a moment.
 *
 * @param turns how fast it turns, in radians a second, whichever way round that is
 * @param round how far round it has turned
 * @param lifts how hard it lifts, in newtons
 * @param set   how hard its blades are set to lift it: more than it does, coming down into its own wash
 */
public record Spin(double turns, double round, double lifts, double set) {

    /** One that lifts as hard as it is set to. */
    public Spin(final double turns, final double round, final double lifts) {
        this(turns, round, lifts, lifts);
    }

    /** Standing. */
    public Spin() {
        this(0, 0, 0);
    }

    /** How fast it turns, in turns a minute. */
    public double rpm() {
        return turns * 30 / Math.PI;
    }
}
