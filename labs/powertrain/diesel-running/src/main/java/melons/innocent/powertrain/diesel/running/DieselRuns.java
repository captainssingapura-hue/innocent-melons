package melons.innocent.powertrain.diesel.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.diesel.DieselBuild;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.voices.BlownVoice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * How a truck's diesel runs, apart from its parts: pulling as its maker says ({@link DieselMotor}), held back as its own
 * brake's lobes have it ({@link DieselBrake}), and heard from the same valves and lobes ({@link DieselVoice}). What a
 * truck goes by and what a bench tries are this one.
 */
public final class DieselRuns implements EngineRuns<BlownVoice.State> {

    private final Motor motor;
    private final Retarder brake;
    private final DieselVoice voice;

    /** Those of one made to {@code build}, pulling as {@code motor} does. */
    public DieselRuns(final DieselBuild build, final Motor motor) {
        this.motor = motor;
        this.brake = new DieselBrake(build, motor.limit()).retarder();
        this.voice = new DieselVoice(build, motor);
    }

    @Override
    public String title() {
        return "The truck's diesel six";
    }

    @Override
    public Motor motor() {
        return motor;
    }

    @Override
    public Optional<Retarder> brake() {
        return Optional.of(brake);
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return OptionalDouble.of(voice.boost().apply(facts).boost());
    }

    @Override
    public PistonSpec spec() {
        return voice.spec();
    }

    @Override
    public BlownVoice voice(final long seed) {
        return voice.voice(seed);
    }
}
