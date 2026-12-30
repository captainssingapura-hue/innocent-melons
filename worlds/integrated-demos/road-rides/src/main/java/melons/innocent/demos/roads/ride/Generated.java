package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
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
record Generated(Generating by, List<RotorFacts> rotors) implements Drive {

    Generated {
        rotors = List.copyOf(rotors);
    }

    /** That of {@code now}, fed by {@code by}. */
    Generated(final Generating by, final Flight now) {
        this(by, now.spins().stream().map(spin -> new RotorFacts(spin.rpm(), Math.abs(spin.lifts()), now.moves().goes()
                .length())).toList());
    }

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
