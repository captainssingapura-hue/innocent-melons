package melons.innocent.core.driving.four;

/**
 * What each of a car's four wheels carries at a moment, square to the road, in newtons: left and right being as its
 * driver sits.
 *
 * @param frontLeft  the front left wheel
 * @param frontRight the front right
 * @param rearLeft   the back left
 * @param rearRight  the back right
 */
public record Loads(double frontLeft, double frontRight, double rearLeft, double rearRight) {

    public Loads {
        if (!(frontLeft >= 0 && frontRight >= 0 && rearLeft >= 0 && rearRight >= 0)) {
            throw new IllegalArgumentException("a wheel carries nothing or more: " + frontLeft + ", " + frontRight
                    + ", " + rearLeft + ", " + rearRight);
        }
    }

    /** All four together: what presses the car on the road. */
    public double sum() {
        return frontLeft + frontRight + rearLeft + rearRight;
    }

    /** The front two. */
    public double front() {
        return frontLeft + frontRight;
    }

    /** The back two. */
    public double rear() {
        return rearLeft + rearRight;
    }

    /** The left two. */
    public double left() {
        return frontLeft + rearLeft;
    }

    /** The right two. */
    public double right() {
        return frontRight + rearRight;
    }

    /** The most any one carries. */
    public double most() {
        return Math.max(Math.max(frontLeft, frontRight), Math.max(rearLeft, rearRight));
    }

    /** The least any one carries. */
    public double least() {
        return Math.min(Math.min(frontLeft, frontRight), Math.min(rearLeft, rearRight));
    }
}
