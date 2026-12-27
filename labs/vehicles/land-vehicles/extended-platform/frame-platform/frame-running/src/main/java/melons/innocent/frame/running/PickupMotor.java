package melons.innocent.frame.running;

import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import java.util.List;

/**
 * How hard a pickup's engine pulls. Where a comparable pickup's maker gives it, it is its own: the V6's and the V8's
 * best, 542 newton metres at 3,000 turns a minute and 325 horsepower at 5,000, 556 at 4,250 and 400 at 6,000; and the
 * heavy one's V8's, 658 at 4,000 and 430 horsepower at 5,500.
 *
 * <p>Claude's estimates, all the rest: how hard they pull between those; their idle; the heavy one's limit, 6,000, as
 * its owners read its red line at 5,500 or 6,000; what turns them over, the heavy one's as the others' for its size;
 * and how heavy what turns in them is.
 *
 * @param engine which engine
 */
public record PickupMotor(PickupEngine engine) {

    private static final double IDLE = 650;
    private static final double DRAGS = 28;
    private static final double RISING = 0.008;
    private static final double HEAVY_DRAGS = 51;
    private static final double HEAVY_RISING = 0.0146;

    /** It. */
    public Motor motor() {
        return switch (engine) {
            case V6 -> new Motor(engine.title(), new Pulling(List.of(new Pulling.At(600, 260), new Pulling.At(1_500,
                    400), new Pulling.At(2_200, 520), new Pulling.At(3_000, 542), new Pulling.At(4_000, 520),
                    new Pulling.At(5_000, 463), new Pulling.At(6_000, 360))), IDLE, 6_000, DRAGS, RISING, 0.26);
            case V8 -> new Motor(engine.title(), new Pulling(List.of(new Pulling.At(600, 330), new Pulling.At(1_500,
                    440), new Pulling.At(2_500, 500), new Pulling.At(4_250, 556), new Pulling.At(6_000, 475),
                    new Pulling.At(6_500, 430))), IDLE, 6_500, DRAGS, RISING, 0.32);
            case TRUCK_V8 -> new Motor(engine.figures().name(), new Pulling(List.of(new Pulling.At(600, 430),
                    new Pulling.At(1_500, 550), new Pulling.At(2_500, 622), new Pulling.At(4_000, 658),
                    new Pulling.At(5_500, 557), new Pulling.At(6_000, 490))), IDLE, 6_000, HEAVY_DRAGS, HEAVY_RISING,
                    0.6);
        };
    }
}
