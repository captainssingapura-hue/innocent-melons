package melons.innocent.frame.running;

import melons.innocent.extended.running.Converter;
import melons.innocent.extended.running.Gearing;
import melons.innocent.extended.running.Motor;
import melons.innocent.extended.running.Pulling;
import melons.innocent.extended.running.Works;
import melons.innocent.glm.engine.TruckEngines;

import java.util.List;

/**
 * What makes the heavy pickup go, as figures. Where a comparable truck's maker gives them they are its own: the ten
 * gears and the reverse of the gearbox it has behind its big V8; its axles, 3.73 as it comes and 4.30 if asked for; and
 * how hard the V8 pulls at its best, 658 newton metres at 4,000 turns a minute, and 430 horsepower at 5,500. Its
 * transfer case's low is 2.72: with that, its first gear and its axles come to the 53 times all told its maker says.
 *
 * <p>Claude's estimates, all the rest: how hard it pulls between those; its idle; its limit, 6,000, as its owners read
 * its red line at 5,500 or 6,000; what turns it over, taken as the light pickup's for its size; how heavy what turns in
 * it is; the converter; how long a change takes, and how soon it changes up driven gently; the brakes; how fast it is
 * let go, 45 m/s; and what is lost on the way to the wheels, set so it gathers speed as one that was timed did.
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
    private static final double IDLE = 650;
    private static final double LIMIT = 6_000;
    private static final double DRAGS = 51;
    private static final double RISING = 0.0146;
    private static final double HEAVY = 0.6;
    private static final double FASTEST = 45;
    private static final double BRAKES = 33_000;

    /** All of it. */
    public Works works() {
        return new Works(motor(), new Converter(88, 1.9, 0.88, 400, 0.1), new Gearing(GEARS, REVERSE, LOW,
                axles.turns(), TAKES, PASSES, EASY), wheel, FASTEST, BRAKES);
    }

    /** Its engine. */
    Motor motor() {
        return new Motor(new TruckEngines().v8().name(), new Pulling(List.of(new Pulling.At(600, 430),
                new Pulling.At(1_500, 550), new Pulling.At(2_500, 622), new Pulling.At(4_000, 658),
                new Pulling.At(5_500, 557), new Pulling.At(6_000, 490))), IDLE, LIMIT, DRAGS, RISING, HEAVY);
    }
}
