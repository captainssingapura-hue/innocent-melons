package melons.innocent.frame.running;

import melons.innocent.extended.running.Gearboxes;
import melons.innocent.extended.running.Hauler;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Shifting;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;

import java.util.OptionalDouble;

/**
 * What a pickup's engine turns on the test stand: the pickup, empty but for whoever drives it, or as full as it may be.
 * Its axles, its brakes and what is lost on the way are those it is driven with ({@link PickupWorks}, {@link
 * HeavyWorks}); how heavy it is and how the air and the road hold it, Claude's estimates.
 *
 * @param engine which engine it has
 */
public record PickupHaul(PickupEngine engine) {

    private static final double WHEEL = 0.39;
    private static final double LOAD = 750;
    private static final double HEAVY_LOAD = 1_450;
    private static final double ROLLS = 0.1175;

    /** It. */
    public Hauler hauler() {
        final boolean heavy = engine == PickupEngine.TRUCK_V8;
        final Works works = new PickupWorks(engine, WHEEL).works();
        final double mass = heavy ? 3_040 : 2_230;
        final double air = heavy ? 1.7 : 1.35;
        final double holds = heavy ? 13_000 : 9_000;
        return new Hauler(works.motor(), new Shifting(works.motor()), heavy ? Gearboxes.HEAVY_TEN_SPEED
                : Gearboxes.TEN_SPEED, behind(works, mass, air, holds), behind(works, mass + (heavy ? HEAVY_LOAD
                : LOAD), air, holds), OptionalDouble.of(works.gearing().last()));
    }

    private Hauler.Behind behind(final Works works, final double mass, final double air, final double holds) {
        return new Hauler.Behind(works.wheel(), new Road(mass, air, ROLLS * mass, holds), works.brakes(),
                works.gearing().passes());
    }
}
