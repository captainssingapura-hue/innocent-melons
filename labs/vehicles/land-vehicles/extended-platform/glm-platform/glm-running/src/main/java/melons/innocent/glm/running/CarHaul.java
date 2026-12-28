package melons.innocent.glm.running;

import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;

import java.util.OptionalDouble;

/**
 * A middling car but for what drives it, as figures, with whoever drives it, or full. It takes the axles that go with
 * its gearbox. All its figures are Claude's estimates.
 */
public record CarHaul() {

    private static final double EMPTY = 1_600;
    private static final double FULL = 2_050;
    private static final double WHEEL = 0.33;
    private static final double AIR = 0.42;
    private static final double ROLLS = 0.12;
    private static final double HOLDS = 9_500;
    private static final double BRAKES = 16_000;
    private static final double PASSES = 0.9;

    /** It. */
    public Hauler hauler() {
        return new Hauler(vehicle(EMPTY), vehicle(FULL));
    }

    private Vehicle vehicle(final double mass) {
        return new Vehicle(OptionalDouble.empty(), WHEEL, new Road(mass, AIR, ROLLS * mass, HOLDS), BRAKES, PASSES);
    }
}
