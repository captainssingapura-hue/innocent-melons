package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Where;

import java.util.Optional;

/**
 * A run's steps kept, each with where it left what is in hand, and checked against one kept before.
 *
 * @param source  what the run is told by, and may be checked against
 * @param keeping what keeps it, if it is kept
 */
record Kept(Source source, Optional<Keeping> keeping) {

    /** The step numbered {@code step}, told {@code told}, which has left {@code what} at {@code stood}. */
    void step(final long step, final Step told, final Where stood, final String what) {
        keeping.ifPresent(kept -> kept.kept(step, told, stood));
        source.check(step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + step + ": " + what + " was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since");
            }
        });
    }
}
