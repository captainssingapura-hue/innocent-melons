package melons.innocent.sound.voices;

import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Sounded;
import melons.innocent.sound.core.Voice;

import java.util.function.Function;

/**
 * An engine and its turbocharger heard as one: each its own voice, the turbocharger's told what {@code blown} makes of
 * what the engine's is, the two added.
 *
 * @param engine the engine's voice
 * @param turbo  its turbocharger's
 * @param blown  how much boost there is, by what the engine does
 */
public record BlownVoice(PistonVoice engine, TurboVoice turbo, Function<EngineFacts, TurboFacts> blown)
        implements Voice<EngineFacts, BlownVoice.State> {

    /**
     * Both as a step left them.
     *
     * @param engine the engine's voice
     * @param turbo  the turbocharger's
     */
    public record State(PistonState engine, TurboState turbo) {
    }

    @Override
    public State rest() {
        return new State(engine.rest(), turbo.rest());
    }

    @Override
    public Sounded<State> sounded(final State before, final EngineFacts was, final EngineFacts now, final Tick tick) {
        final Sounded<PistonState> fired = engine.sounded(before.engine(), was, now, tick);
        final Sounded<TurboState> spun = turbo.sounded(before.turbo(), blown.apply(was), blown.apply(now), tick);
        final double[] both = fired.block().samples();
        for (int i = 0; i < both.length; i++) {
            both[i] += spun.block().at(i);
        }
        return new Sounded<>(new State(fired.state(), spun.state()), new Block(both));
    }
}
