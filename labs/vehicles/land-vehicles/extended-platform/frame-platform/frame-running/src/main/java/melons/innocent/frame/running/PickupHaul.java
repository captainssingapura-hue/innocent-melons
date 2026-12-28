package melons.innocent.frame.running;

import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.frame.pickup.spec.FrameSize;

import java.util.OptionalDouble;

/**
 * A pickup but for what drives it, as figures, empty but for whoever drives it and as full as it may be: the heavy one
 * as {@link HeavyHaul} has it, the light one as said here. Whichever engine is in it, it is this.
 *
 * <p>Where a comparable pickup's maker gives them they are its own: its transfer case's low, 2.64, and its axles',
 * 4.10, as it comes with tyres of this size. Claude's estimates, all the rest: how heavy it is and how the air and the
 * road hold it, what is lost on the way to the wheels, the brakes, and how fast it is let go, 48 m/s.
 *
 * @param size  which it is
 * @param wheel how high its axles are over the road, in metres
 */
public record PickupHaul(FrameSize size, double wheel) {

    /** What holds its wheels back rolling, in newtons for each kilogram. */
    static final double ROLLS = 0.1175;
    private static final double WHEEL = 0.39;
    private static final double LOW = 2.64;
    private static final double AXLES = 4.10;
    private static final double PASSES = 0.9;
    private static final double FASTEST = 48;
    private static final double BRAKES = 24_000;
    private static final double MASS = 2_230;
    private static final double LOAD = 750;
    private static final double AIR = 1.35;
    private static final double HOLDS = 9_000;

    /** One on the tyres it comes with. */
    public PickupHaul(final FrameSize size) {
        this(size, WHEEL);
    }

    /** It. */
    public Hauler hauler() {
        return size == FrameSize.HEAVY ? new HeavyHaul(HeavyAxles.STANDARD, wheel).hauler()
                : new Hauler(vehicle(MASS), vehicle(MASS + LOAD));
    }

    private Vehicle vehicle(final double mass) {
        return new Vehicle(OptionalDouble.of(AXLES), LOW, wheel, new Road(mass, AIR, ROLLS * mass, HOLDS), BRAKES,
                PASSES, FASTEST);
    }
}
