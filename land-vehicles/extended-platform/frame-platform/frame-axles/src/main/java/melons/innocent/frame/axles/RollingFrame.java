package melons.innocent.frame.axles;

import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.model.FrameSoFar;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * A pickup's frame on its axles: the front one on wishbones, where the frame has anything to hinge them in; the rear
 * one of the kind the frame is made for.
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
        if (frame.suspension().wishbones()) {
            joined.addAll(new FrontAxle(front()).joined(bare));
        }
        joined.addAll(rear.joined(bare));
        return new Platform("The pickup's frame on its axles", bare.root(), joined);
    }

    /** Its front axle's points; refused where the frame has none yet. */
    private FrontPoints front() {
        if (!frame.suspension().wishbones()) {
            throw new IllegalStateException(frame.size().title() + ": no front axle under its frame yet");
        }
        return new FrontPoints(frame);
    }

    /** Where its right wheels stand and on which tyres: the front one, then the rear. */
    public List<Stood> wheels() {
        final FrontPoints front = front();
        return List.of(new Stood("front", front.wheel(), front.wheelSize()),
                new Stood("rear", rear.wheel(), rear.size()));
    }

    /**
     * How hard its front springs push back, each wheel pushed down with {@code standing} newtons as it stands; the
     * rear's are its rear axle's ({@link RearEnd#springing}).
     */
    public Springing frontSprings(final double standing) {
        return new FrontSpringing(front(), standing);
    }

    /**
     * Where all of its front axle has got to, its left wheel {@code left} up from where it stands, its right {@code
     * right}.
     */
    public Posture frontPosed(final double left, final double right) {
        return new FrontPosed(front()).at(left, right);
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new FrameSoFar(frame).stood(platform());
    }
}
