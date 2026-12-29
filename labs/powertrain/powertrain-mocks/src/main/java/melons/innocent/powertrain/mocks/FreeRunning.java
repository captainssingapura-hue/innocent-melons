package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.core.Voice;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * An engine that breathes freely, as its sheet has it run.
 *
 * @param sheet it
 */
record FreeRunning(MotorSheet sheet) implements EngineRuns<PistonState> {

    @Override
    public String title() {
        return sheet.title();
    }

    @Override
    public Motor motor() {
        return sheet.motor();
    }

    @Override
    public Optional<Retarder> brake() {
        return Optional.empty();
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return OptionalDouble.empty();
    }

    @Override
    public PistonSpec spec() {
        return new MotorVoice(sheet).spec();
    }

    @Override
    public Voice<EngineFacts, PistonState> voice(final long seed) {
        return new PistonVoice(spec(), seed);
    }
}
