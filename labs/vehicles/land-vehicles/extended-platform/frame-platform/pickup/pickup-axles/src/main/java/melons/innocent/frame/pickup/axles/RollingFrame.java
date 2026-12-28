package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.pickup.model.FrameSoFar;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A pickup's frame on its axles: the front one on wishbones, where the frame has anything to hinge them in, and else
 * a live one on coils; the rear one of the kind the frame is made for.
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
        joined.addAll(front().joined(bare));
        joined.addAll(rear.joined(bare));
        return new Platform("The pickup's frame on its axles", bare.root(), joined);
    }

    /** Its front axle, of the kind the frame has anything to hold. */
    private FrontEnd front() {
        return frame.suspension().wishbones() ? new FrontAxle(new FrontPoints(frame))
                : new LiveFrontAxle(new LiveFrontPoints(frame));
    }

    /** Where its right wheels stand and on which tyres: the front one, then the rear. */
    public List<Stood> wheels() {
        final FrontEnd front = front();
        return List.of(new Stood("front", front.wheel(), front.size()),
                new Stood("rear", rear.wheel(), rear.size()));
    }

    /**
     * How hard its front springs push back, each wheel pushed down with {@code standing} newtons as it stands; the
     * rear's are its rear axle's ({@link RearEnd#springing}).
     */
    public Springing frontSprings(final double standing) {
        return front().springing(standing);
    }

    /**
     * What the front propeller shaft is bolted to on a live front axle, its left wheel {@code left} up from where it
     * stands and its right {@code right}; none on wishbones.
     */
    public Optional<Flange> frontFlange(final double left, final double right) {
        return front().flange(left, right);
    }

    /**
     * Where all of its front axle has got to, its left wheel {@code left} up from where it stands, its right {@code
     * right}.
     */
    public Posture frontPosed(final double left, final double right) {
        return front().posed(left, right);
    }

    /**
     * What turns in its axles, as it stands, with the propeller shafts called {@code front} and {@code back} or with a
     * wheel; but not what bends as it turns, {@link #frontShafts}.
     */
    public List<Spinning> turning(final String front, final String back) {
        final List<Spinning> all = new ArrayList<>(front().turning(front));
        all.addAll(rear.turning(back));
        return all;
    }

    /**
     * Where the shafts in its front axle have got to, its left wheel {@code left} up from where it stands and its right
     * {@code right}, those to them turned so many radians as the wheels roll ahead; none where it has none.
     */
    public Posture frontShafts(final double left, final double right, final double turnedLeft,
                               final double turnedRight) {
        return front().shafts(left, right, turnedLeft, turnedRight);
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new FrameSoFar(frame).stood(platform());
    }
}
