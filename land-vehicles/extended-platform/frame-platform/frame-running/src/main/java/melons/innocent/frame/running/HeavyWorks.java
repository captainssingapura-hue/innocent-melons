package melons.innocent.frame.running;

import melons.innocent.extended.running.Converter;
import melons.innocent.extended.running.Gearing;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;

import java.util.List;

/**
 * What makes the heavy pickup go, as figures. Where a comparable truck's maker gives them they are its own: the ten
 * gears and the reverse of the gearbox it has behind its big V8; and its axles, 3.73 as it comes and 4.30 if asked
 * for; how hard the V8 pulls is that engine's own ({@link PickupMotor}). Its transfer case's low is 2.72: with that,
 * its first gear and its axles come to the 53 times all told its maker says.
 *
 * <p>Claude's estimates, all the rest: the converter; how long a change takes, and how soon it changes up driven
 * gently; the brakes; how fast it is let go, 45 m/s; and what is lost on the way to the wheels, set so it gathers
 * speed as one that was timed did.
 *
 * @param axles which axles it has
 * @param wheel how high they are over the road, in metres
 */
public record HeavyWorks(HeavyAxles axles, double wheel) {

    private static final List<Double> GEARS = List.of(4.615, 2.919, 2.132, 1.773, 1.519, 1.277, 1.000, 0.851, 0.687,
            0.632);
    private static final double REVERSE = 4.695;
    private static final double LOW = 2.72;
    private static final double TAKES = 0.3;
    private static final double PASSES = 0.82;
    private static final double EASY = 500;
    private static final double FASTEST = 45;
    private static final double BRAKES = 33_000;

    /** All of it. */
    public Works works() {
        return new Works(new PickupMotor(PickupEngine.TRUCK_V8).motor(), new Converter(88, 1.9, 0.88, 400,
                0.1), new Gearing(GEARS, REVERSE, LOW,
                axles.turns(), TAKES, PASSES, EASY), wheel, FASTEST, BRAKES);
    }
}
