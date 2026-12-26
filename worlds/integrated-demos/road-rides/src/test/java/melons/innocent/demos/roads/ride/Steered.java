package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import java.util.function.LongFunction;

/**
 * Steps told by whoever is at the keys in a test, step by step as what it watches stands: each step is what
 * {@code told} says for its number, for as many as {@code length}. It ends of itself.
 */
final class Steered implements Source {

    private final long length;
    private LongFunction<Step> told = step -> new Step();

    /** As many as {@code length} steps. */
    Steered(final long length) {
        this.length = length;
    }

    /** From now on told by {@code by}. */
    void by(final LongFunction<Step> by) {
        told = by;
    }

    @Override
    public Step step(final long step, final int left) {
        return told.apply(step);
    }

    @Override
    public boolean over(final long steps) {
        return steps >= length;
    }

    @Override
    public long length() {
        return length;
    }

    @Override
    public boolean ends() {
        return true;
    }
}
