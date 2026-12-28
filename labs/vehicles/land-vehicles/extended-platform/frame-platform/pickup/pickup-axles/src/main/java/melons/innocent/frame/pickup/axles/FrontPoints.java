package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.pickup.model.Crossbar;
import melons.innocent.frame.pickup.spec.ArmBracket;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The points the light pickup's front axle is made to, on its right: across as x from the middle, up as y over the
 * ground, along as z from the axle, ahead. Two wishbones hinged in the frame's brackets, a coil round its damper from
 * the lower one up to the tower, and the steering gear ahead of the axle. Where the frame holds them is the frame's;
 * the rest is chosen, so that the wheel keeps its toe as it goes up and down and leans in as it goes up.
 *
 * @param frame     the frame it is under
 * @param track     how far apart its wheels are, middle to middle
 * @param wheelSize its wheels' size
 */
public record FrontPoints(PickupFrame frame, double track, WheelSize wheelSize) implements WheelEnd {

    /** How far each end of the rack goes, at most, either way. */
    public static final double LOCK = 6;

    /** Under the light pickup: as wide as the off-road one its figures are after, on its tyres. */
    public FrontPoints(final PickupFrame frame) {
        this(frame, 188, new WheelSize(315, 70, 17));
    }

    /** The point {@code in} inboard of the wheel's middle, {@code up} over it, {@code along} ahead of the axle. */
    private Vec3 out(final double in, final double up, final double along) {
        return new Vec3(track / 2 - in, wheelSize.radius() + up, along);
    }

    @Override
    public String called() {
        return "front ";
    }

    @Override
    public Vec3 wheel() {
        return out(0, 0, 0);
    }

    @Override
    public Vec3 hub() {
        return out(8, 0, 0);
    }

    @Override
    public Vec3 disc() {
        return out(3.5, 0, 0);
    }

    @Override
    public Vec3 hubFace() {
        return out(1, 0, 0);
    }

    @Override
    public Vec3 caliper() {
        return out(15, 4, -14.5);
    }

    @Override
    public Map<String, Vec3> carried() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("lower arm", lowerBall());
        named.put("upper arm", upperBall());
        named.put("tie rod", tieRodOuter());
        return named;
    }

    /** Each on a ball pin: the upper arm's down into it, the others' up. */
    @Override
    public Map<String, Vec3> axes() {
        final Map<String, Vec3> axes = new LinkedHashMap<>();
        axes.put("lower arm", new Vec3(0, 1, 0));
        axes.put("upper arm", new Vec3(0, -1, 0));
        axes.put("tie rod", new Vec3(0, 1, 0));
        return axes;
    }

    @Override
    public boolean forged() {
        return true;
    }

    /** Its carrier is bored for a half shaft, whether one goes through it or not. */
    @Override
    public boolean driven() {
        return true;
    }

    /** The ball the lower wishbone carries the wheel by, low inside the wheel. */
    public Vec3 lowerBall() {
        return out(13, -14.5, 1.5);
    }

    /** The one the upper guides it by, inboard of the tyre and a little behind, so the wheel trails. */
    public Vec3 upperBall() {
        return out(24, 30.4, -2);
    }

    /** Where the tie rod turns it, ahead of the axle. */
    public Vec3 tieRodOuter() {
        return out(12, -7.6, 13);
    }

    /** Where the rack ends. */
    public Vec3 rackEnd() {
        return out(48, -2.6, 14);
    }

    /** Where the steering gear is bolted to the front crossmember. */
    public Vec3 steeringMount() {
        final Crossmember front = frame.frontCrossmembers().getFirst();
        final Crossbar bar = new Crossbar(frame, front);
        return bar.at().plus(bar.behind());
    }

    /** The upper wishbone's hinge: the middles of its two bushes, the front one first. */
    public List<Vec3> upperHinge() {
        return frame.suspension().upper().stream().map(this::bolt).toList();
    }

    /** The lower's. */
    public List<Vec3> lowerHinge() {
        return frame.suspension().lower().stream().map(this::bolt).toList();
    }

    private Vec3 bolt(final ArmBracket bracket) {
        return new Vec3(bracket.out(), bracket.up(), bracket.along());
    }

    /** Where the anti-roll bar's link is held on the lower wishbone: over its front leg, clear of the tie rod. */
    public Vec3 antiRollLink() {
        return lowerHinge().getFirst().plus(new Vec3(14.6, 3, -5.7));
    }

    /** Where the damper stands on the lower wishbone: behind the axle, so a drive shaft could pass ahead of it. */
    public Vec3 damperFoot() {
        return new Vec3(68, wheelSize.radius() - 8.3, -8);
    }

    /** Where it is held up in the tower. */
    public Vec3 damperTop() {
        return new Vec3(frame.suspension().tower().out(), frame.suspension().tower().up(),
                frame.suspension().tower().along());
    }
}
