package melons.innocent.frame.running;

import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.powertrain.petrol.running.HaulingPulls;
import melons.innocent.powertrain.running.Motor;

/**
 * How hard a pickup's engine pulls, as those made to haul do ({@link HaulingPulls}).
 *
 * @param engine which engine
 */
public record PickupMotor(PickupEngine engine) {

    /** It. */
    public Motor motor() {
        return switch (engine) {
            case V6 -> new HaulingPulls(engine.title()).six();
            case V8 -> new HaulingPulls(engine.title()).eight();
            case TRUCK_V8 -> new HaulingPulls(engine.figures().name()).pushrodEight();
        };
    }
}
