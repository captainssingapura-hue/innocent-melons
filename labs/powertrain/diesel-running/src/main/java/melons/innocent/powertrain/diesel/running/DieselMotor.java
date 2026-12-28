package melons.innocent.powertrain.diesel.running;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Starter;

import java.util.List;

/**
 * How a truck's diesel of 14.8 litres pulls. Its maker's sheet: 1,850 pound feet, 2,508 newton metres, from 975 turns a
 * minute, 1,638 at 1,625, which is 505 horsepower; idling at 600.
 *
 * <p>Claude's estimates, all the rest: that it pulls its hardest on to 1,430, where that is 505 horsepower too; how
 * hard it pulls under 975 and over 1,625; where its fuel is held back, 2,100; what it takes to turn it over, and how
 * hard it is to speed up; and what its starter turns it with, a truck's being much stronger than a car's.
 */
public record DieselMotor() {

    private static final double IDLE = 600;
    private static final double LIMIT = 2_100;
    private static final double DRAGS = 110;
    private static final double RISING = 0.07;
    private static final double HEAVY = 4;
    private static final Starter STARTER = new Starter(380, 200, 150);

    /** It. */
    public Motor motor() {
        return new Motor("Diesel six", new Pulling(List.of(new Pulling.At(600, 1_400), new Pulling.At(800, 2_050),
                new Pulling.At(975, 2_508), new Pulling.At(1_430, 2_508), new Pulling.At(1_625, 2_221),
                new Pulling.At(1_800, 1_900), new Pulling.At(2_100, 1_150))), IDLE, LIMIT, DRAGS, RISING, HEAVY,
                STARTER);
    }
}
