package melons.innocent.tenancies.lettings;

import melons.innocent.core.attributes.Existence;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Frame;

/**
 * A letting as it is worked out: the tenancy as an existence of its own; the room it is let, in its own frame; and how
 * its frame lies in its building's, which is where the scene sets it.
 *
 * @param letting what was said
 * @param tenancy the tenancy, known by its own address
 * @param room    its room, in its own frame
 * @param frame   its frame, in its building's
 */
public record Tenanted(Letting letting, Existence tenancy, Bounds room, Frame frame) {
}
