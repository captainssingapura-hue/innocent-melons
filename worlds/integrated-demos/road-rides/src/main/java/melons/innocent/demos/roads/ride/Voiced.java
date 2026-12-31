package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Kind;
import melons.innocent.sound.core.Part;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.AirFacts;
import melons.innocent.sound.voices.AirState;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.RotorFacts;
import melons.innocent.sound.voices.RotorState;

/**
 * A machine's drivetrain heard step by step: its engine's voice, told what the drivetrain says of itself
 * ({@link Spoken}), giving its part of the step's sound.
 *
 * @param engine the voice, as far as it has been heard
 * @param rotors each of its rotors', if it has any
 * @param air    that of the air past it, if it is heard
 */
record Voiced(Playing<EngineFacts, ?> engine, List<Playing<RotorFacts, RotorState>> rotors,
              Optional<Playing<AirFacts, AirState>> air) {

    /** The parts of the step {@code tick}'s sound, the drivetrain then as {@code now} is. */
    List<Part> parts(final Drive now, final Tick tick) {
        final Spoken says = new Spoken(now);
        final List<Part> all = new ArrayList<>();
        all.add(new Part(Kind.ENGINE, engine.next(says.engine(), tick)));
        for (int k = 0; k < rotors.size(); k++) {
            all.add(new Part(Kind.ROTORS, rotors.get(k).next(says.rotors().get(k), tick)));
        }
        air.ifPresent(one -> all.add(new Part(Kind.WIND, one.next(says.air(), tick))));
        return all;
    }
}
