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
 * The light pickup's frame on its axles, both ends: the front one on wishbones, the rear one independent too.
 *
 * @param frame  the frame's figures
 * @param spring which spring its rear axle stands on, each side
 */
public record RollingFrame(PickupFrame frame, RearSpring spring) {

    /** On coils at both ends. */
    public RollingFrame(final PickupFrame frame) {
        this(frame, new CoilSpring());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = new FrameSoFar(frame).platform();
        final List<Connection> joined = new ArrayList<>(bare.connections());
        joined.addAll(new FrontAxle(new FrontPoints(frame)).joined(bare));
        joined.addAll(new IndependentRear(new IndependentPoints(frame), spring).joined(bare));
        return new Platform("The pickup's frame on its axles", bare.root(), joined);
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new FrameSoFar(frame).stood(platform());
    }
}
