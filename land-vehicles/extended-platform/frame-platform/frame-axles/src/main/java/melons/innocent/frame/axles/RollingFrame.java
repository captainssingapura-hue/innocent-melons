package melons.innocent.frame.axles;

import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.frame.model.FrameSoFar;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * The light pickup's frame on its axles, both ends: the front one on wishbones, the rear one of the kind the frame is
 * made for.
 *
 * @param frame the frame's figures
 * @param rear  its rear axle
 */
public record RollingFrame(PickupFrame frame, RearEnd rear) {

    /** Its rear axle independent, on {@code spring} each side. */
    public RollingFrame(final PickupFrame frame, final RearSpring spring) {
        this(frame, new IndependentRear(new IndependentPoints(frame), spring));
    }

    /** On what comes with the kind of rear axle it is made for: leaf springs, or coils. */
    public RollingFrame(final PickupFrame frame) {
        this(frame, switch (frame.kind()) {
            case INDEPENDENT -> new IndependentRear(new IndependentPoints(frame), new CoilSpring());
            case LEAF -> new LeafRear(new LeafPoints(frame));
        });
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = new FrameSoFar(frame).platform();
        final List<Connection> joined = new ArrayList<>(bare.connections());
        joined.addAll(new FrontAxle(new FrontPoints(frame)).joined(bare));
        joined.addAll(rear.joined(bare));
        return new Platform("The pickup's frame on its axles", bare.root(), joined);
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new FrameSoFar(frame).stood(platform());
    }
}
