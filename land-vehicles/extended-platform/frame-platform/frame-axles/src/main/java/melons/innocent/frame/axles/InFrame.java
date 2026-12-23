package melons.innocent.frame.axles;

import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;

import java.util.stream.Stream;

/**
 * A frame's own parts, by name, for what is joined to them.
 *
 * @param frame the frame
 */
record InFrame(Platform frame) {

    /** The part called {@code name}. */
    Part named(final String name) {
        return frame.connections().stream().flatMap(c -> Stream.of(c.carrier(), c.carried()))
                .filter(p -> p.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nothing in the frame called " + name));
    }
}
