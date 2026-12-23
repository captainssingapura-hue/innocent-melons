package melons.innocent.frame.spec;

import java.util.List;

/**
 * What a frame has for its engine and what goes with that; and with them its brackets for the tank and the exhaust
 * ({@link Underslung}).
 *
 * @param engine       what the engine's mounts stand on
 * @param differential what a front differential is hung by
 * @param bar          what the front anti-roll bar turns in
 */
public record Fittings(EngineShelf engine, List<MountEye> differential, BarBracket bar) {

    public Fittings {
        differential = List.copyOf(differential);
    }
}
