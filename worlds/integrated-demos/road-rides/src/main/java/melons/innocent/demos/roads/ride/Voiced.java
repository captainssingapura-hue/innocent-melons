package melons.innocent.demos.roads.ride;

import java.util.List;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Kind;
import melons.innocent.sound.core.Part;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.EngineFacts;

/**
 * A machine's drivetrain heard step by step: its engine's voice, told what the drivetrain says of itself
 * ({@link Spoken}), giving its part of the step's sound.
 *
 * @param engine the voice, as far as it has been heard
 */
record Voiced(Playing<EngineFacts, ?> engine) {

    /** The parts of the step {@code tick}'s sound, the drivetrain then as {@code now} is. */
    List<Part> parts(final Drive now, final Tick tick) {
        return List.of(new Part(Kind.ENGINE, engine.next(new Spoken(now).engine(), tick)));
    }
}
