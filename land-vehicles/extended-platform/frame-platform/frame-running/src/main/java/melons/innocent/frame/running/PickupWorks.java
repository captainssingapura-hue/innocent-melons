package melons.innocent.frame.running;

import melons.innocent.extended.running.Converter;
import melons.innocent.extended.running.Gearing;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.spec.FrameSize;

import java.util.List;

/**
 * What makes a pickup go, as figures: the heavy one's as {@link HeavyWorks} has them, the light one's as said here.
 *
 * <p>Where a comparable pickup's maker gives them they are its own: its ten gears and its reverse; its transfer
 * case's low, 2.64, and its axles', 4.10, as it comes with tyres of this size; how hard its engine pulls is that
 * engine's own ({@link PickupMotor}). Claude's estimates, all the rest: the converter, how long a change takes, what
 * is lost on the way to the wheels, the brakes, and how fast it is let go, 48 m/s.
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
    private static final double FASTEST = 48;
    private static final double BRAKES = 24_000;

    /** All of it. */
    public Works works() {
        if (engine.size() == FrameSize.HEAVY) {
            return heavy().works();
        }
        return new Works(new PickupMotor(engine).motor(), new Converter(100, 1.9, 0.88, 250, 0.06),
                new Gearing(GEARS, REVERSE, LOW, AXLES,
                TAKES, PASSES, EASY), wheel, FASTEST, BRAKES);
    }

    /** The heavy pickup's, its axles as it comes. */
    private HeavyWorks heavy() {
        return new HeavyWorks(HeavyAxles.STANDARD, wheel);
    }
}
