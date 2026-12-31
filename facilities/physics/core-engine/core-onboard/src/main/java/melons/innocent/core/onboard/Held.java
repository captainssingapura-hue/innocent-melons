package melons.innocent.core.onboard;

/**
 * What an autopilot is set to hold.
 *
 * @param heading which way it is to point, in radians to the right of the way along
 * @param high    how high it is to be, in metres, as the world has heights
 * @param speed   how fast it is to go through the air, in metres a second
 */
public record Held(double heading, double high, double speed) {

    public Held {
        if (!(speed > 0 && Double.isFinite(heading) && Double.isFinite(high))) {
            throw new IllegalArgumentException("it flies some way at some speed: " + heading + ", " + high + ", "
                    + speed);
        }
    }

    /** How far to the right of {@code other} its heading is, or to the left of it, whichever is the shorter way. */
    public double off(final double other) {
        return Math.IEEEremainder(heading - other, 2 * Math.PI);
    }
}
