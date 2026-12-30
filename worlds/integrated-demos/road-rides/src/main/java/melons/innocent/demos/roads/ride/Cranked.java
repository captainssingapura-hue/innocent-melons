package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Pistons;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

/**
 * An aeroplane's engine with pistons and the propeller it turns, as that is read and heard.
 *
 * @param by     the engine, as the flying engine left it
 * @param rpm    how fast it and the propeller turn, in turns a minute
 * @param rotors what the propeller says of itself to its voice
 * @param air    what the air past it says of itself to its voice
 */
record Cranked(Pistons by, double rpm, List<RotorFacts> rotors, AirFacts air) implements Rotored {

    /** How far its throttle is open with nothing taken of it. */
    private static final double IDLES = 0.06;

    Cranked {
        rotors = List.copyOf(rotors);
    }

    /** That of {@code now}, turned by {@code by}. */
    Cranked(final Pistons by, final Flight now) {
        this(by, now.rpm(), new Turning(now).facts(), new Turning(now).air());
    }

    @Override
    public EngineFacts said() {
        return new EngineFacts(rpm, by.runs() ? IDLES + (1 - IDLES) * by.works() : 0, by.runs() ? by.works() : 0);
    }
}
