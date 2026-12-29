package melons.innocent.core.offroad;

/**
 * A gyroplane's rotor and its propeller at a moment, in radians and seconds.
 *
 * @param turns  how fast the rotor turns
 * @param round  how far round it is
 * @param back   how far it is leant back over the vehicle
 * @param aside  and to its right
 * @param pushed how far round the propeller is
 */
public record Rotor(double turns, double round, double back, double aside, double pushed) {

    /** Standing. */
    public Rotor() {
        this(0, 0, 0, 0, 0);
    }

    /** How fast the rotor turns, in turns a minute. */
    public double rpm() {
        return turns * 30 / Math.PI;
    }
}
