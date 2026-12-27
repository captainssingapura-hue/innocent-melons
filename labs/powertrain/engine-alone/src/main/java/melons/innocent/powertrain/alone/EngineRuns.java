package melons.innocent.powertrain.alone;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * How an engine runs, apart from its parts: how hard it pulls, how its own brake holds it back, and what it sounds
 * like. All that a vehicle needs of an engine to go and be heard; with its parts, {@link EngineAlone}.
 *
 * @param <S> what its voice keeps between steps
 */
public interface EngineRuns<S> {

    /** What it is called, in a few words. */
    String title();

    /** How hard it pulls, and how fast it may turn. */
    Motor motor();

    /** Its own brake, where it has one. */
    Optional<Retarder> brake();

    /** How much of all its boost there is as {@code facts} have it; none where nothing blows it. */
    OptionalDouble boost(EngineFacts facts);

    /** What its voice is made from. */
    PistonSpec spec();

    /** It heard, its chances drawn from {@code seed}. */
    Voice<EngineFacts, S> voice(long seed);
}
