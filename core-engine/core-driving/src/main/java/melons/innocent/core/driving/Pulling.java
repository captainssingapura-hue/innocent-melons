package melons.innocent.core.driving;

/**
 * The simplest drivetrain: a power, as much of it as the throttle asks, no more than the tyres can pass on; less what
 * the air takes, by its drag area, and the tyres' rolling. It has no gears and no revs. For a machine whose own
 * drivetrain cannot be stepped as a value, and for planning how fast a machine can gather speed.
 *
 * @param power   its most power, in watts
 * @param mass    the machine's and its rider's, in kilograms
 * @param drag    its drag area, in square metres
 * @param most    the most pull the tyres pass on, in metres a second each second
 * @param rolling how hard the tyres roll, as a share of the weight
 */
public record Pulling(double power, double mass, double drag, double most, double rolling) implements Drive {

    /** The density of the air, in kilograms a cubic metre; under this speed power is taken at this speed. */
    private static final double AIR = 1.2;
    private static final double SLOWEST = 8;
    private static final double G = 9.81;

    public Pulling {
        if (!(power > 0 && mass > 0 && drag >= 0 && most > 0 && rolling >= 0)) {
            throw new IllegalArgumentException("a drivetrain pulls some mass with some power: " + power + ", " + mass);
        }
    }

    /** A naked bike of 85 kW, 265 kg with its rider, as the user's trial has one. */
    public Pulling() {
        this(85_000, 265, 0.5, 10.8, 0.02);
    }

    /** How hard it can pull at most going {@code speed}, the throttle wide open, less nothing. */
    public double most(final double speed) {
        return Math.min(most, power / (mass * Math.max(speed, SLOWEST)));
    }

    /** What the air and the tyres' rolling take going {@code speed}. */
    public double lost(final double speed) {
        return 0.5 * AIR * drag * speed * speed / mass + rolling * G;
    }

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        final double lost = speed > 0 ? lost(speed) : 0;
        return new Pulled(this, told.throttle() * most(speed) - lost);
    }

    @Override
    public double rpm() {
        return 0;
    }

    @Override
    public String gear() {
        return "-";
    }
}
