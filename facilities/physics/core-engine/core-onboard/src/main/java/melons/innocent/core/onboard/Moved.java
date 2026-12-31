package melons.innocent.core.onboard;

/**
 * What whoever flies an aeroplane by hand does just now, each from less one to one, nought let go.
 *
 * @param pitch the stick back, for its nose to come up, or forward
 * @param roll  the stick to the right, or to the left
 * @param yaw   the right pedal, or the left
 * @param power more of it, or less, the longer the more
 */
public record Moved(double pitch, double roll, double yaw, double power) {

    public Moved {
        if (!(Math.abs(pitch) <= 1 && Math.abs(roll) <= 1 && Math.abs(yaw) <= 1 && Math.abs(power) <= 1)) {
            throw new IllegalArgumentException("each is moved within its reach: " + pitch + ", " + roll + ", " + yaw
                    + ", " + power);
        }
    }

    /** All let go. */
    public Moved() {
        this(0, 0, 0, 0);
    }

    /** Whether any is moved. */
    public boolean touched() {
        return pitch != 0 || roll != 0 || yaw != 0 || power != 0;
    }
}
