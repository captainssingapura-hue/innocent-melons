package melons.innocent.frame.running;

import melons.innocent.extended.running.Converter;
import melons.innocent.extended.running.Gearing;
import melons.innocent.extended.running.Motor;
import melons.innocent.extended.running.Pulling;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.spec.FrameSize;

import java.util.List;

/**
 * What makes a pickup go, as figures: the heavy one's as {@link HeavyWorks} has them, the light one's as said here.
 *
 * <p>Where a comparable pickup's maker gives them they are its own: its ten gears
 * and its reverse; its transfer case's low, 2.64, and its axles', 4.10, as it comes with tyres of this size; and how
 * hard its V6 and its V8 pull at their best, 542 newton metres at 3,000 turns a minute and 325 horsepower at 5,000, 556
 * at 4,250 and 400 at 6,000. Claude's estimates, all the rest: how hard they pull between those, what turns them over,
 * how heavy what turns in them is, the converter, how long a change takes, what is lost on the way to the wheels, the
 * brakes, and how fast it is let go, 48 m/s.
 *
 * @param engine which engine it has
 * @param wheel  how high its axles are over the road, in metres
 */
public record PickupWorks(PickupEngine engine, double wheel) {

    private static final List<Double> GEARS = List.of(4.696, 2.985, 2.146, 1.769, 1.520, 1.275, 1.000, 0.854, 0.689,
            0.636);
    private static final double REVERSE = 4.866;
    private static final double LOW = 2.64;
    private static final double AXLES = 4.10;
    private static final double TAKES = 0.3;
    private static final double PASSES = 0.9;
    private static final double EASY = 850;
    private static final double IDLE = 650;
    private static final double DRAGS = 28;
    private static final double RISING = 0.008;
    private static final double FASTEST = 48;
    private static final double BRAKES = 24_000;

    /** All of it. */
    public Works works() {
        if (engine.size() == FrameSize.HEAVY) {
            return heavy().works();
        }
        return new Works(motor(), new Converter(100, 1.9, 0.88, 250, 0.06), new Gearing(GEARS, REVERSE, LOW, AXLES,
                TAKES, PASSES, EASY), wheel, FASTEST, BRAKES);
    }

    /** The heavy pickup's, its axles as it comes. */
    private HeavyWorks heavy() {
        return new HeavyWorks(HeavyAxles.STANDARD, wheel);
    }

    /** Its engine. */
    Motor motor() {
        return switch (engine) {
            case V6 -> new Motor(engine.title(), new Pulling(List.of(new Pulling.At(600, 260), new Pulling.At(1_500,
                    400), new Pulling.At(2_200, 520), new Pulling.At(3_000, 542), new Pulling.At(4_000, 520),
                    new Pulling.At(5_000, 463), new Pulling.At(6_000, 360))), IDLE, 6_000, DRAGS, RISING, 0.26);
            case V8 -> new Motor(engine.title(), new Pulling(List.of(new Pulling.At(600, 330), new Pulling.At(1_500,
                    440), new Pulling.At(2_500, 500), new Pulling.At(4_250, 556), new Pulling.At(6_000, 475),
                    new Pulling.At(6_500, 430))), IDLE, 6_500, DRAGS, RISING, 0.32);
            case TRUCK_V8 -> heavy().motor();
        };
    }
}
