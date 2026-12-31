package melons.innocent.demos.roads.ride;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;

import java.util.List;

/**
 * An airliner's jets, as they are read and heard. Their fans have no voices of their own beside theirs.
 *
 * @param by  them, as the flying engine left them
 * @param rpm how fast their fans turn, in turns a minute
 * @param air what the air past it says of itself to its voice
 */
record Streaming(Jets by, double rpm, AirFacts air) implements Rotored {

    /** Those of {@code now}. */
    Streaming(final Jets by, final Flight now) {
        this(by, now.spins().stream().mapToDouble(spin -> spin.rpm()).average().orElse(0), new Turning(now).air());
    }

    @Override
    public List<RotorFacts> rotors() {
        return List.of();
    }

    @Override
    public EngineFacts said() {
        final double works = by.works().stream().mapToDouble(one -> one).average().orElse(0);
        return new EngineFacts(rpm, works, works);
    }
}
