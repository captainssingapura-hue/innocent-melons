package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Turbines;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.GasTurbine;
import melons.innocent.sound.voices.RotorFacts;

/**
 * An aircraft's turbines and what they turn, as that is read and heard.
 *
 * @param by     the turbines, as the flying engine left them
 * @param rpm    how fast its large rotor turns, in turns a minute
 * @param rotors what its rotors say of themselves to their voices, each in its place
 * @param air    what the air past it says of itself to its voice
 */
record Shafted(Turbines by, double rpm, List<RotorFacts> rotors, AirFacts air) implements Rotored {

    Shafted {
        rotors = List.copyOf(rotors);
    }

    /** That of {@code now}, turned by {@code by}. */
    Shafted(final Turbines by, final Flight now) {
        this(by, now.rpm(), new Turning(now).facts(), new Turning(now).air());
    }

    @Override
    public EngineFacts said() {
        return new EngineFacts(by.turns() * new GasTurbine().turns(), by.turns(), by.works());
    }
}
