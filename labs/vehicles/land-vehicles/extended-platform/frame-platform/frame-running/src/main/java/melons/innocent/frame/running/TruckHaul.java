package melons.innocent.frame.running;

import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;

import java.util.OptionalDouble;

/**
 * A road tractor and its trailer going, whatever drives it: all of the truck behind its gearbox.
 *
 * <p>Its maker's: its axles', 2.41, as the driven pair is made. Laden it is as heavy as the law of the United States
 * lets it be, 80,000 pounds, 36,287 kg. Claude's estimates, all the rest: how far round its wheels roll, 0.4955 m,
 * which has the diesel it comes with turning at 1,290 a minute at 100 km/h; how heavy it is empty; how the air, the
 * road and its brakes hold it; and what is lost on the way to its wheels.
 */
public record TruckHaul() {

    private static final double AXLES = 2.41;
    private static final double WHEEL = 0.4955;
    private static final double LADEN = 36_287;
    private static final double EMPTY = 15_000;
    /** The truck alone, and how hard its driven wheels then push before they slip, so little being on them. */
    private static final double ALONE = 9_000;
    private static final double HELD = 28_000;
    private static final double AIR = 5.5;
    /** What holds its wheels back rolling, for each kilogram; and how hard its brakes do, all on. */
    private static final double ROLLS = 0.06;
    private static final double STOPS = 5;
    private static final double HOLDS = 120_000;
    private static final double PASSES = 0.93;

    /** How much air it pushes, its trailer behind it, in square metres: an estimate. */
    public double air() {
        return AIR;
    }

    /** The truck with its trailer, empty and as full as it may be. */
    public Hauler hauler() {
        return new Hauler(vehicle(EMPTY), vehicle(LADEN));
    }

    /** The truck by itself, drawing nothing: a sleeper's, whoever drives it aboard. */
    public Vehicle alone() {
        return vehicle(ALONE, HELD);
    }

    private Vehicle vehicle(final double mass) {
        return vehicle(mass, HOLDS);
    }

    private Vehicle vehicle(final double mass, final double holds) {
        return new Vehicle(OptionalDouble.of(AXLES), WHEEL, new Road(mass, AIR, ROLLS * mass, holds), STOPS * mass,
                PASSES);
    }
}
