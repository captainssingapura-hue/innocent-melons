package melons.innocent.frame.running;

import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.powertrain.diesel.running.DieselMotor;
import melons.innocent.powertrain.diesel.running.DieselRuns;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.sound.voices.BlownVoice;

/** What a truck comes with to drive it: its diesel, and the gearbox of twelve gears its maker puts behind that. */
public record TruckUnit() {

    /** It. */
    public PowerUnit<BlownVoice.State> unit() {
        return new PowerUnit<>(new DieselRuns(new TruckBuilds().six(), new DieselMotor().motor()),
                Gearboxes.TRUCK_TWELVE_SPEED);
    }
}
