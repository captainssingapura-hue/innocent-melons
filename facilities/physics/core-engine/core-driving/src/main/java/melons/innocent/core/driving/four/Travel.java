package melons.innocent.core.driving.four;

/**
 * How far each of a car's four springs is pressed in beyond where it stands still on level ground, in metres: below
 * nought where it is let out. For drawing each wheel where its spring has it.
 *
 * @param frontLeft  the front left wheel's
 * @param frontRight the front right's
 * @param rearLeft   the back left's
 * @param rearRight  the back right's
 */
public record Travel(double frontLeft, double frontRight, double rearLeft, double rearRight) {

    /** Each spring of {@code car} pressed by what its wheel carries, {@code loads}, the world pulling {@code pull}. */
    public Travel(final Car car, final Loads loads, final double pull) {
        final double front = car.mass() * pull * car.front() / 2;
        final double rear = car.mass() * pull * (1 - car.front()) / 2;
        this((loads.frontLeft() - front) / car.springFront(), (loads.frontRight() - front) / car.springFront(),
                (loads.rearLeft() - rear) / car.springRear(), (loads.rearRight() - rear) / car.springRear());
    }

    /** How far the body is pressed down, on the mean of the four. */
    public double heave() {
        return (frontLeft + frontRight + rearLeft + rearRight) / 4;
    }
}
