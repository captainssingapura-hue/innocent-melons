package melons.innocent.frame.running;

import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;

import java.util.OptionalDouble;

/**
 * The heavy pickup but for what drives it, as figures. Where a comparable truck's maker gives them they are its own:
 * its axles, 3.73 as it comes and 4.30 if asked for. Its transfer case's low is 2.72: with that, the first gear of the
 * gearbox it comes with and its axles come to the 53 times all told its maker says.
 *
 * <p>Claude's estimates, all the rest: how heavy it is and how the air and the road hold it; the brakes; how fast it
 * is let go, 45 m/s; and what is lost on the way to the wheels and in turning them faster, set so it gathers speed as
 * one that was timed did.
 *
 * @param axles which axles it has
 * @param wheel how high they are over the road, in metres
 */
public record HeavyHaul(HeavyAxles axles, double wheel) {

    private static final double LOW = 2.72;
    private static final double PASSES = 0.74;
    private static final double FASTEST = 45;
    private static final double BRAKES = 33_000;
    private static final double MASS = 3_040;
    private static final double LOAD = 1_450;
    private static final double AIR = 1.7;
    private static final double HOLDS = 13_000;

    /** It, empty and laden. */
    public Hauler hauler() {
        return new Hauler(vehicle(MASS), vehicle(MASS + LOAD));
    }

    private Vehicle vehicle(final double mass) {
        return new Vehicle(OptionalDouble.of(axles.turns()), LOW, wheel, new Road(mass, AIR, PickupHaul.ROLLS * mass,
                HOLDS), BRAKES, PASSES, FASTEST);
    }
}
