package melons.innocent.core.flying;

/**
 * One of an aircraft's rotors at a moment.
 *
 * @param turns how fast it turns, in radians a second, whichever way round that is
 * @param round how far round it has turned
 * @param lifts how hard it lifts, in newtons
 */
public record Spin(double turns, double round, double lifts) {

    /** Standing. */
    public Spin() {
        this(0, 0, 0);
    }

    /** How fast it turns, in turns a minute. */
    public double rpm() {
        return turns * 30 / Math.PI;
    }
}
