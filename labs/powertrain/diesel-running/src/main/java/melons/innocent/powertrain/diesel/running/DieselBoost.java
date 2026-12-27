package melons.innocent.powertrain.diesel.running;

import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.TurboFacts;

import java.util.function.Function;

/**
 * How hard a truck diesel's turbocharger blows for what the engine does, a share of all it can: with its fuel, all of
 * it once the engine pulls its hardest and turns that fast; and with its brake on, what each cylinder lets out turning
 * it too, the more the faster. Claude's estimates; how it lags behind is the turbocharger's voice's.
 *
 * @param idle how fast the engine idles, where there is none
 * @param full how fast it turns when there may be all of it
 * @param most how fast it may turn, where its brake makes the most
 */
public record DieselBoost(double idle, double full, double most) implements Function<EngineFacts, TurboFacts> {

    /** How much of all its boost its brake makes at the most. */
    private static final double BRAKED = 0.8;

    @Override
    public TurboFacts apply(final EngineFacts facts) {
        final double pulled = facts.load() * Math.clamp((facts.revs() - idle) / (full - idle), 0, 1);
        final double braked = facts.throttle() > 0 ? 0 : BRAKED * facts.braking() * Math.clamp((facts.revs() - idle)
                / (most - idle), 0, 1);
        return new TurboFacts(facts.revs(), facts.throttle(), Math.max(pulled, braked));
    }
}
