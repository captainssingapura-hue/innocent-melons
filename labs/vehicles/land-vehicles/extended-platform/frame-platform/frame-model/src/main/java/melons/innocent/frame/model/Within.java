package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A frame put together again within what was built on it: for one whose steel alone is thicker or thinner, as big
 * outside as it was.
 *
 * @param own the frame's own parts, put together
 */
record Within(Assembled own) {

    /** {@code built} with this frame's parts in place of those of the same names in it, all else where it was. */
    Assembled in(final Assembled built) {
        final Set<String> named = own.placed().keySet().stream().map(PartAt::said).collect(Collectors.toSet());
        final Map<PartAt, Vec3> placed = new HashMap<>(own.placed());
        built.placed().forEach((part, where) -> {
            if (!named.contains(part.said())) {
                placed.put(part, where);
            }
        });
        return new Assembled(placed, built.gaps(), built.unreached());
    }
}
