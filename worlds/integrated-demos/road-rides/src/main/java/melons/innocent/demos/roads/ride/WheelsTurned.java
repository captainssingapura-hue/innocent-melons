package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.alone.EngineSaid;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.vehicles.driven.Hauling;
import melons.innocent.vehicles.driven.Pushing;

/**
 * What turns a vehicle's wheels off the road, as it is read and heard. The off-road engine steps it along with the
 * wheels, so nothing here moves it on, and it pulls nothing by itself.
 *
 * @param by it, as that engine left it
 */
record WheelsTurned(Drivetrain by) implements Drive {

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        return new Pulled(this, 0);
    }

    @Override
    public double rpm() {
        return by.rpm();
    }

    @Override
    public String gear() {
        return by.gear();
    }

    /** What its engine says of itself to its voice. */
    EngineFacts said() {
        return switch (by) {
            case Hauling hauling -> new EngineSaid(hauling.hauled().stood()).facts();
            case Pushing pushing -> new EngineSaid(pushing.stood()).facts();
            default -> new EngineFacts(Math.max(0, by.rpm()));
        };
    }
}
