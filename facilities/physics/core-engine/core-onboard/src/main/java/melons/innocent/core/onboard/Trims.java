package melons.innocent.core.onboard;

/**
 * Where the controls stand for an aeroplane to go on as it is to with nothing asked of it, as that has been found out
 * on the way.
 *
 * @param pitch the stick to and fro
 * @param roll  and to either side
 * @param yaw   the pedals
 * @param power the power
 */
public record Trims(double pitch, double roll, double yaw, double power) {

    /** Nothing found out yet: half the power is a good guess. */
    public Trims() {
        this(0, 0, 0, 0.5);
    }
}
