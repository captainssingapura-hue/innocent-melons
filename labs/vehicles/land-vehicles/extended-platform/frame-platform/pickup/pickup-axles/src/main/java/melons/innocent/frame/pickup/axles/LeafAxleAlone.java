package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A live axle on its leaf springs with no frame over it, to be looked at beside one of another size: its springs, its
 * shackles, its dampers and all that is at its ends where they are when it stands.
 *
 * @param size how big it is
 */
public record LeafAxleAlone(FrameSize size) {

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final LeafRear rear = new LeafRear(points());
        final Part axle = rear.axle();
        return new Platform(size.title() + "'s rear axle", axle, rear.alone(axle));
    }

    private LeafPoints points() {
        return new LeafPoints(new PickupFrame(size, RearKind.LEAF));
    }

    /** It put together: the ground at nought, and its middle at nought along. */
    public Assembled assembled() {
        final Assembled made = new Assembly(platform()).assembled();
        final Vec3 at = new Vec3(0, points().middle().y(), 0);
        final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
        made.placed().forEach((part, where) -> placed.put(part, where.plus(at)));
        return new Assembled(placed, made.gaps(), made.unreached());
    }
}
