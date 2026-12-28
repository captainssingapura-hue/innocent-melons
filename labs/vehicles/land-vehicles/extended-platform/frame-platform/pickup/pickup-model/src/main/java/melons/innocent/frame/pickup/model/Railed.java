package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.Station;

import java.util.List;

/**
 * The frame's right rail seen from one of its pieces' own frame: the frame's figures, said from {@code from}.
 *
 * @param frame the frame's figures
 * @param from  where the piece's own frame is in the frame's
 */
record Railed(PickupFrame frame, Vec3 from) {

    /** One whose own frame is at the rail's middle at {@code along}. */
    Railed(final PickupFrame frame, final double along) {
        this(frame, new Vec3(frame.across().at(along).middle(), frame.upright().at(along).middle(), along));
    }

    /** The rail's four sides at {@code along}, there and as the frame has them. */
    Section at(final double along) {
        final Station across = frame.across().at(along + from.z());
        final Station upright = frame.upright().at(along + from.z());
        return new Section(across.near() - from.x(), across.far() - from.x(), upright.near() - from.y(),
                upright.far() - from.y());
    }

    /** {@code holes} there. */
    List<Box.Punched> punched(final List<Hole> holes) {
        return holes.stream().map(h -> new Box.Punched(h.along() - from.z(), at(h.along() - from.z()).middle()
                + h.up(), h.length(), h.high())).toList();
    }

    /** Halfway up the rail's outer side at the frame's {@code along}, or its inner side. */
    Vec3 side(final double along, final boolean outer) {
        final Section here = at(along - from.z());
        return new Vec3(outer ? here.outer() : here.inner(), here.middle(), along - from.z());
    }
}
