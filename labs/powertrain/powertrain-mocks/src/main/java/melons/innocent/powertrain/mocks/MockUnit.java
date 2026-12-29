package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.gearing.Gears;
import melons.innocent.powertrain.gearing.HaulStand;
import melons.innocent.powertrain.gearing.Ladder;
import melons.innocent.powertrain.gearing.Load;
import melons.innocent.powertrain.gearing.Shifting;

import java.util.Optional;

/**
 * An engine with the gears behind it, each as its sheet says: all that drives something, before any of it is made.
 *
 * @param engine the engine
 * @param gears  the gears
 */
public record MockUnit(MotorSheet engine, GearSheet gears) {

    /** It turning {@code load} ahead. */
    public HaulStand ahead(final Load load) {
        return through(gears.gears(), load);
    }

    /** It turning {@code load} back: with nothing but its gear for that, and {@code load} said the way that goes. */
    public HaulStand back(final Load load) {
        return through(gears.gears().with(new Ladder(gears.back())), load);
    }

    private HaulStand through(final Gears by, final Load load) {
        return new HaulStand(engine.motor(), Optional.empty(), by, gears.shifting().orElseGet(() -> new Shifting(engine
                .motor())), load);
    }
}
