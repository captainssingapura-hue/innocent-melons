package melons.innocent.glm.running;

import melons.innocent.extended.running.Gearboxes;
import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Shifting;
import melons.innocent.powertrain.running.Motor;

import java.util.OptionalDouble;

/**
 * What a car's engine turns on the test stand: a middling car, whichever engine it has, with whoever drives it, or
 * full. It takes the axles that go with its gearbox. All its figures are Claude's estimates.
 *
 * @param motor the engine it has
 */
public record CarHaul(Motor motor) {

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
        return new Hauler(motor, new Shifting(motor), own(), behind(EMPTY), behind(FULL), OptionalDouble.empty());
    }

    /** The lightest dual clutch that can take it; or the automatic, behind an engine too strong for the light one. */
    private Gearboxes own() {
        return Gearboxes.DUAL_CLUTCH.fits(motor) ? Gearboxes.DUAL_CLUTCH : Gearboxes.STRONG_EIGHT_SPEED;
    }

    private Hauler.Behind behind(final double mass) {
        return new Hauler.Behind(WHEEL, new Road(mass, AIR, ROLLS * mass, HOLDS), BRAKES, PASSES);
    }
}
