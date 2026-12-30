package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

/**
 * An aircraft's turbines and what they turn, as that is read and heard. The turbines themselves are not heard yet.
 *
 * @param rpm    how fast its large rotor turns, in turns a minute
 * @param rotors what its rotors say of themselves to their voices, each in its place
 */
record Shafted(double rpm, List<RotorFacts> rotors) implements Rotored {

    Shafted {
        rotors = List.copyOf(rotors);
    }

    /** That of {@code now}. */
    Shafted(final Flight now) {
        this(now.rpm(), new Turning(now).facts());
    }

    @Override
    public EngineFacts said() {
        return new EngineFacts(0);
    }
}
