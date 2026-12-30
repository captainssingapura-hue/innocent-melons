package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.powertrain.alone.EngineSaid;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;
import melons.innocent.vehicles.driven.Generating;

/**
 * An aircraft's generator, as it is read and heard. The flying engine steps it along with the rotors, so nothing here
 * moves it on, and it pulls nothing.
 *
 * @param by     it, as that engine left it
 * @param rotors what its rotors say of themselves to their voices, each in its place
 */
record Generated(Generating by, List<RotorFacts> rotors) implements Rotored {

    Generated {
        rotors = List.copyOf(rotors);
    }

    /** That of {@code now}, fed by {@code by}. */
    Generated(final Generating by, final Flight now) {
        this(by, new Turning(now).facts());
    }

    @Override
    public double rpm() {
        return by.rpm();
    }

    @Override
    public EngineFacts said() {
        return new EngineSaid(by.stood()).facts();
    }
}
