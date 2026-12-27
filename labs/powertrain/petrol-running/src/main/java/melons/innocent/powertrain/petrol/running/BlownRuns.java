package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.BlownVoice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.TurboVoice;
import melons.innocent.sound.voices.Turbocharger;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A petrol engine running, its turbocharger heard with it.
 *
 * @param title what it is called
 * @param motor how hard it pulls, blown
 * @param spec  what its voice is made from
 * @param turbo its turbocharger; two alike are heard as one
 * @param blown how much that blows
 */
public record BlownRuns(String title, Motor motor, PistonSpec spec, Turbocharger turbo, Blowing blown)
        implements EngineRuns<BlownVoice.State> {

    public BlownRuns {
        if (spec.idle() != motor.idle() || spec.limit() != motor.limit()) {
            throw new IllegalArgumentException(title + ": heard idling and held back where it is");
        }
    }

    /** It has none. */
    @Override
    public Optional<Retarder> brake() {
        return Optional.empty();
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return OptionalDouble.of(blown.apply(facts).boost());
    }

    @Override
    public Voice<EngineFacts, BlownVoice.State> voice(final long seed) {
        return new BlownVoice(new PistonVoice(spec, seed), new TurboVoice(turbo, seed + 1), blown);
    }
}
