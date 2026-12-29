package melons.innocent.powertrain.mocks;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.voices.BlownVoice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.TurboFacts;
import melons.innocent.sound.voices.TurboVoice;
import melons.innocent.sound.voices.Turbocharger;
import melons.innocent.sound.core.Voice;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * An engine blown by a turbocharger, as its sheet has it run, that heard with it: blowing as hard as the engine is
 * worked, once that turns as fast as it first pulls its hardest. A diesel's is larger, whistles lower and lets go no
 * boost. Claude's estimates.
 *
 * @param sheet it
 */
record BlownRunning(MotorSheet sheet) implements EngineRuns<BlownVoice.State> {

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
        return OptionalDouble.of(blows(facts).boost());
    }

    @Override
    public PistonSpec spec() {
        return new MotorVoice(sheet).spec();
    }

    @Override
    public Voice<EngineFacts, BlownVoice.State> voice(final long seed) {
        final Turbocharger turbo = sheet.diesel() ? new Turbocharger(4_200, 0.15, 0.7, 1.6, 0.02, 0.05, 0, 0.25, 0,
                0.25, 0.3) : new Turbocharger(5_200, 0.25);
        return new BlownVoice(new PistonVoice(spec(), seed), new TurboVoice(turbo, seed + 1), this::blows);
    }

    private TurboFacts blows(final EngineFacts facts) {
        final double most = new Pulling(sheet.pulls()).most();
        final double full = sheet.pulls().stream().filter(at -> at.metres() >= most).findFirst().orElseThrow().revs();
        return new TurboFacts(facts.revs(), facts.throttle(), facts.load() * Math.clamp((facts.revs() - sheet.idle())
                / (full - sheet.idle()), 0, 1));
    }
}
