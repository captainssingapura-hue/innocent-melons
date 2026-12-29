package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Drive;
import melons.innocent.glm.running.MotorcycleAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;

/**
 * What a machine is heard by, made before it is heard: the voice of its engine, with its turbocharger's in it where it
 * has one. A car's is that of the very engine that pulls it, whichever that is.
 *
 * @param engine the engine's voice
 */
record Voices(Voice<EngineFacts, ?> engine) {

    private static final long SEED = 1;

    /** The motorcycle's: its twin, breathing freely. */
    Voices() {
        this(new MotorcycleAlone().voice().voice(SEED));
    }

    /** The engine's of {@code unit}. */
    Voices(final PowerUnit<?> unit) {
        this(unit.engine());
    }

    /** That of {@code engine}. */
    Voices(final EngineRuns<?> engine) {
        this(engine.voice(SEED));
    }

    /** It heard from now, first told what {@code first} says. */
    Voiced heard(final Drive first) {
        return new Voiced(playing(engine, new Spoken(first).engine()));
    }

    private <S> Playing<EngineFacts, S> playing(final Voice<EngineFacts, S> voice, final EngineFacts first) {
        return new Playing<>(voice, first);
    }
}
