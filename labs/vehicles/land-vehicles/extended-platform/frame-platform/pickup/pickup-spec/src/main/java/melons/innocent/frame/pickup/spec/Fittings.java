package melons.innocent.frame.pickup.spec;

import java.util.List;
import java.util.Optional;

/**
 * What a frame has for its engine and what goes with that.
 *
 * @param engine       what the engine's mounts stand on
 * @param differential what a front differential is hung by; none where it is in a live axle
 * @param bar          what the front anti-roll bar turns in, where that is the frame
 * @param under        its brackets for the tank and the exhaust
 */
public record Fittings(EngineRest engine, List<MountEye> differential, Optional<BarBracket> bar, Underslung under) {

    public Fittings {
        differential = List.copyOf(differential);
    }
}
