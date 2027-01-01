package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import melons.innocent.core.driving.Drive;
import melons.innocent.glm.running.MotorcycleAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.AirVoice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.FanJetSpec;
import melons.innocent.sound.voices.FanJetVoice;
import melons.innocent.sound.voices.GasTurbine;
import melons.innocent.sound.voices.GasTurbineVoice;
import melons.innocent.sound.voices.RotorFacts;
import melons.innocent.sound.voices.RotorSpec;
import melons.innocent.sound.voices.RotorVoice;

/**
 * What a machine is heard by, made before it is heard: the voice of its engine, with its turbocharger's in it where it
 * has one. A car's is that of the very engine that pulls it, whichever that is.
 *
 * @param engine the engine's voice
 * @param rotors each of its rotors', if it has any
 * @param air    that of the air past it, if it is heard
 */
record Voices(Voice<EngineFacts, ?> engine, List<RotorVoice> rotors, Optional<AirVoice> air) {

    private static final long SEED = 1;

    Voices {
        rotors = List.copyOf(rotors);
    }

    /** That of an engine, and nothing beside it. */
    Voices(final Voice<EngineFacts, ?> engine) {
        this(engine, List.of(), Optional.empty());
    }

    /** The same with those rotors, no two standing alike. */
    Voices beside(final List<RotorSpec> others) {
        return new Voices(engine, IntStream.range(0, others.size()).mapToObj(k -> new RotorVoice(others.get(k), SEED + 1
                + k)).toList(), air);
    }

    /** The same with the air heard going past. */
    Voices aired() {
        return new Voices(engine, rotors, Optional.of(new AirVoice(SEED + 1 + rotors.size())));
    }

    /** The motorcycle's: its twin, breathing freely. */
    Voices() {
        this(new MotorcycleAlone().voice().voice(SEED));
    }

    /** The engine's of {@code unit}. */
    Voices(final PowerUnit<?> unit) {
        this(unit.engine());
    }

    /** That of gas turbines. */
    Voices(final GasTurbine turbines) {
        this(new GasTurbineVoice(turbines, SEED));
    }

    /** That of an airliner's jets. */
    Voices(final FanJetSpec jets) {
        this(new FanJetVoice(jets, SEED));
    }

    /** That of {@code engine}. */
    Voices(final EngineRuns<?> engine) {
        this(engine.voice(SEED));
    }

    /** It heard from now, first told what {@code first} says. */
    Voiced heard(final Drive first) {
        final List<RotorFacts> turning = new Spoken(first).rotors();
        return new Voiced(playing(engine, new Spoken(first).engine()), IntStream.range(0, rotors.size()).mapToObj(k ->
                new Playing<>(rotors.get(k), turning.get(k))).toList(), air.map(one -> new Playing<>(one, new
                        Spoken(first).air())));
    }

    private <S> Playing<EngineFacts, S> playing(final Voice<EngineFacts, S> voice, final EngineFacts first) {
        return new Playing<>(voice, first);
    }
}
