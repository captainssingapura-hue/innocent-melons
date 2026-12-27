package melons.innocent.frame.axles;

import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.stream.Stream;

/**
 * What has been joined to a frame so far, by name, for what is joined to it next.
 *
 * @param frame the frame, with it
 */
public record InFrame(Platform frame) {

    /** The part called {@code name}. */
    public Part named(final String name) {
        return frame.connections().stream().flatMap(c -> Stream.of(c.carrier(), c.carried()))
                .filter(p -> p.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nothing in the frame called " + name));
    }
}
