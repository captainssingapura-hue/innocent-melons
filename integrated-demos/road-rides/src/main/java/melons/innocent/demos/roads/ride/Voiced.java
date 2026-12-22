package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Kind;
import melons.innocent.sound.core.Part;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.TurboFacts;
import melons.innocent.sound.voices.TurboState;
import melons.innocent.sound.voices.TurboVoice;

/**
 * A machine's drivetrain heard step by step: its engine's voice, and its turbocharger's beside it where it has one,
 * each told what the drivetrain says of itself ({@link Spoken}) and each giving its part of the step's sound, both of
 * the engine's kind.
 */
final class Voiced {

    private final Playing<EngineFacts, PistonState> engine;
    private final Optional<Playing<TurboFacts, TurboState>> turbo;

    /** {@code engine}'s voice, and {@code turbo}'s where there is one, first told what {@code first} says. */
    Voiced(final PistonVoice engine, final Optional<TurboVoice> turbo, final Drive first) {
        this.engine = new Playing<>(engine, new Spoken(first).engine());
        this.turbo = turbo.map(voice -> new Playing<>(voice, new Spoken(first).turbo()));
    }

    /** The parts of the step {@code tick}'s sound, the drivetrain then as {@code now} is. */
    List<Part> parts(final Drive now, final Tick tick) {
        final Spoken spoken = new Spoken(now);
        final List<Part> parts = new ArrayList<>(List.of(new Part(Kind.ENGINE, engine.next(spoken.engine(), tick))));
        turbo.ifPresent(charger -> parts.add(new Part(Kind.ENGINE, charger.next(spoken.turbo(), tick))));
        return parts;
    }
}
