package melons.innocent.core.mechanism;

/**
 * The engine for a round body that turns about its middle and goes nowhere, as a turntable does: it knows how heavy and
 * how big the body is and how hard it is turned, so it comes to its speed the more slowly the more is on it.
 *
 * @param mass    how heavy it is, in kilograms
 * @param radius  how far out it reaches, in centimetres
 * @param torque  how hard it can be turned, in newton metres
 * @param fastest how fast it turns at most, in degrees a second
 */
public record Spun(double mass, double radius, double torque, double fastest) {

    private static final double METRE = 100;

    public Spun {
        if (!(mass > 0) || !(radius > 0) || !(torque > 0) || !(fastest > 0)) {
            throw new IllegalArgumentException("a round body, turned somehow: " + mass + ", " + radius + ", " + torque
                    + ", " + fastest);
        }
    }

    /**
     * How it stands a tick of so many {@code seconds} on from {@code now}, to turn at so many degrees a second, with so
     * many kilograms on it, taken to be at its edge; and {@code held} where something is in its way.
     */
    public Swung stepped(final Swung now, final double wanted, final double load, final boolean held,
                         final double seconds) {
        if (held) {
            return new Swung(now.degrees(), 0);
        }
        final double out = radius / METRE;
        final double gathers = Math.toDegrees(torque / ((mass / 2 + load) * out * out)) * seconds;
        final double turning = now.turning() + Math.clamp(Math.clamp(wanted, -fastest, fastest) - now.turning(),
                -gathers, gathers);
        final double degrees = (now.degrees() + turning * seconds) % 360;
        return new Swung(degrees < 0 ? degrees + 360 : degrees, turning);
    }
}
