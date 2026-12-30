package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.powertrain.alone.EngineSaid;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.vehicles.driven.Generating;

/**
 * An aircraft's generator, as it is read and heard. The flying engine steps it along with the rotors, so nothing here
 * moves it on, and it pulls nothing.
 *
 * @param by it, as that engine left it
 */
record Generated(Generating by) implements Drive {

    @Override
    public Pulled pulled(final double speed, final Told told, final double seconds) {
        return new Pulled(this, 0);
    }

    @Override
    public double rpm() {
        return by.rpm();
    }

    /** It has none. */
    @Override
    public String gear() {
        return "-";
    }

    /** What its engine says of itself to its voice. */
    EngineFacts said() {
        return new EngineSaid(by.stood()).facts();
    }
}
