package melons.innocent.sound.core;

import java.util.List;
import melons.innocent.core.tick.Tick;

/**
 * A voice played through a list of facts, a step each, from rest and from its first step: every sample, one after
 * another. For tests, and for a sound made whole at once, a file of a sweep, say.
 *
 * @param rate the sound's rate
 */
public record Rendering(Rate rate) {

    /** At 48,000 samples a second. */
    public Rendering() {
        this(new Rate());
    }

    /** {@code voice} told {@code facts}, a step each: all its samples. */
    public <F, S> double[] rendered(final Voice<F, S> voice, final List<F> facts) {
        final Playing<F, S> playing = new Playing<>(voice, facts.getFirst());
        final double[] out = new double[facts.size() * rate.perStep()];
        for (int s = 0; s < facts.size(); s++) {
            playing.next(facts.get(s), new Tick(s, rate.steps())).copied(out, s * rate.perStep());
        }
        return out;
    }
}
