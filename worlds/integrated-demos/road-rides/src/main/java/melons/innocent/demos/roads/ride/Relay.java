package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;

/**
 * Where the parts of a run of several are told their steps from: each is told the step it is next handed, whatever
 * its number, and is never over and never checked, the run of them all being kept, checked and ended as one
 * ({@link Together}). To be used on one thread.
 */
final class Relay implements Source {

    private Step next = new Step();

    /** The step whoever is stepped next is told. */
    void next(final Step step) {
        next = step;
    }

    @Override
    public Step step(final long step, final int left) {
        return next;
    }

    @Override
    public boolean over(final long steps) {
        return false;
    }

    @Override
    public long length() {
        return Long.MAX_VALUE;
    }

    @Override
    public boolean ends() {
        return false;
    }
}
