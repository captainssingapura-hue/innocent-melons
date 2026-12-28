package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A petrol engine running, heard by its cylinders alone: one that breathes freely, or whose turbocharger is not heard.
 *
 * @param title what it is called
 * @param motor how hard it pulls
 * @param spec  what its voice is made from
 */
public record PetrolRuns(String title, Motor motor, PistonSpec spec) implements EngineRuns<PistonState> {

    public PetrolRuns {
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
        return OptionalDouble.empty();
    }

    @Override
    public Voice<EngineFacts, PistonState> voice(final long seed) {
        return new PistonVoice(spec, seed);
    }
}
