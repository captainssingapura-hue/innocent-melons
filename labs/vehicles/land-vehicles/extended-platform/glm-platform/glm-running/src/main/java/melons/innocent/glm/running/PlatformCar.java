package melons.innocent.glm.running;

import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Vehicle;
import melons.innocent.glm.model.Proportions;
import melons.innocent.glm.model.Santana;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.petrol.running.FreeSix;
import melons.innocent.powertrain.petrol.running.RangeAlone;

import java.util.OptionalDouble;

/**
 * The cars there are on the platform, each but for what drives it; and what it comes with to drive it, which any other
 * engine and gearbox may take the place of. Each on its own wheels, with the axles that go with its gearbox.
 *
 * <p>All their figures are Claude's estimates, with whoever drives them.
 */
public enum PlatformCar {

    /** The large SUV, a V6 breathing freely in it and an automatic behind that. */
    LARGE_SUV(2_100, 0.95, 0.95, 9.5),

    /** The retro saloon, built as a fast one of its kind is: the V6 turbocharged, a dual clutch behind it. */
    RETRO_SALOON(1_650, 0.7, 1.05, 11.5);

    private static final double METRE = 100;
    private static final double FALLS = 9.81;
    /** What holds its wheels back rolling, a share of its weight; and what of the engine's pull comes to them. */
    private static final double ROLLS = 0.015;
    private static final double PASSES = 0.9;

    private final double mass;
    private final double air;
    private final double grips;
    private final double stops;

    /** So heavy, pushing so much air, its tyres holding such a share of its weight and its brakes stopping it so. */
    PlatformCar(final double mass, final double air, final double grips, final double stops) {
        this.mass = mass;
        this.air = air;
        this.grips = grips;
        this.stops = stops;
    }

    /** It, whatever drives it. */
    public Vehicle vehicle() {
        final double weight = mass * FALLS;
        return new Vehicle(OptionalDouble.empty(), proportions().tyre() / METRE, new Road(mass, air, ROLLS * weight,
                grips * weight), stops * mass, PASSES);
    }

    /** What it comes with. */
    public PowerUnit<?> unit() {
        return switch (this) {
            case LARGE_SUV -> new PowerUnit<>(new FreeSix().runs(), Gearboxes.EIGHT_SPEED);
            case RETRO_SALOON -> new PowerUnit<>(RangeAlone.SIX.runs(), Gearboxes.STRONG_DUAL_CLUTCH);
        };
    }

    private Proportions proportions() {
        return this == RETRO_SALOON ? new Santana().proportions() : new Proportions();
    }
}
