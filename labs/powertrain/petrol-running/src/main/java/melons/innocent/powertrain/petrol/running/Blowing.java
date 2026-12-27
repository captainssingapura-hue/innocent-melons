package melons.innocent.powertrain.petrol.running;

import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.TurboFacts;

import java.util.function.Function;

/**
 * How hard a petrol engine's turbocharger blows for what the engine does, a share of all it can: as hard as the engine
 * is worked, once that turns fast enough. Claude's estimate; how it lags behind is the turbocharger's voice's.
 *
 * @param none how fast the engine turns when there first is any
 * @param full how fast when there may be all of it
 */
public record Blowing(double none, double full) implements Function<EngineFacts, TurboFacts> {

    public Blowing {
        if (!(none >= 0 && full > none)) {
            throw new IllegalArgumentException("none, and then all of it: " + none + ", " + full);
        }
    }

    @Override
    public TurboFacts apply(final EngineFacts facts) {
        return new TurboFacts(facts.revs(), facts.throttle(), facts.load() * Math.clamp((facts.revs() - none)
                / (full - none), 0, 1));
    }
}
