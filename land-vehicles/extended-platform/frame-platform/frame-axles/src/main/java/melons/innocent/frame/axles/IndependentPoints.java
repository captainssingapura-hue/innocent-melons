package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.FiveLinkPoints;
import melons.innocent.extended.rear.SubframeRun;
import melons.innocent.frame.spec.ArmBracket;
import melons.innocent.frame.spec.IndependentMounts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.SpringShelf;
import melons.innocent.frame.spec.SubframeMount;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The points the light pickup's independent rear axle is made to, on its right: the GLM's five links and its subframe,
 * laid out again for wider wheels and to go under a ladder frame's rails. The upper links are lower than the GLM's, to
 * clear the rail as the wheel comes up; the lower rear one is farther back, so its spring and damper stand behind the
 * half shaft. Where the frame holds them is the frame's; the rest was searched for, so that the wheel keeps its toe as
 * it goes up and down, leans in as it goes up, and nothing meets anything on the way.
 *
 * @param frame     the frame it is under
 * @param track     how far apart its wheels are, middle to middle
 * @param wheelSize its wheels' size
 */
public record IndependentPoints(PickupFrame frame, double track, WheelSize wheelSize) implements FiveLinkPoints {

    /** How far out along the spring's link the spring stands, and the damper; how far over it and behind that one. */
    private static final double SPRING = 0.5;
    private static final double DAMPER = 0.76;
    private static final double DAMPER_OVER = 3;
    private static final double DAMPER_BEHIND = 3;

    /** Under the light pickup: as wide as the off-road one its figures are after, on its tyres. */
    public IndependentPoints(final PickupFrame frame) {
        this(frame, 187, new WheelSize(315, 70, 17));
    }

    /** How its subframe runs: over the differential's nose, down to the links, and up behind to the rail. */
    public SubframeRun run() {
        return new SubframeRun(new Vec3(0, 9.5, 22),
                List.of(new Vec3(18, 8.5, 22), new Vec3(29, 2, 24.6), new Vec3(39, 1.4, 29.5)),
                List.of(new Vec3(30.5, 1.5, 22.8), new Vec3(30, -1.5, 14), new Vec3(30.5, -6, 5), new Vec3(32, -8.5, -6),
                        new Vec3(32.5, -9.5, -16), new Vec3(33.5, -6, -24), new Vec3(37.5, 7.5, -27.5)), -9);
    }

    @Override
    public Vec3 at(final double x, final double up, final double along) {
        return new Vec3(x, wheelSize.radius() + up, along - frame.wheelbase());
    }

    /** The same, {@code in} inboard of the wheel's middle. */
    private Vec3 out(final double in, final double up, final double along) {
        return at(track / 2 - in, up, along);
    }

    @Override
    public String called() {
        return "rear ";
    }

    @Override
    public boolean forged() {
        return false;
    }

    @Override
    public boolean driven() {
        return true;
    }

    @Override
    public double arch() {
        return 0;
    }

    /** Back, clear of the upper rear link's fork on the carrier. */
    @Override
    public double toeBow() {
        return -4;
    }

    @Override
    public double pinned() {
        return 3.9;
    }

    @Override
    public Map<String, Vec3> carried() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("upper front", upperFrontOuter());
        named.put("upper rear", upperRearOuter());
        named.put("spring link", springOuter());
        named.put("lower front", lowerFrontOuter());
        named.put("toe link", toeOuter());
        return named;
    }

    @Override
    public Map<String, Vec3> axes() {
        final Map<String, Vec3> axes = new LinkedHashMap<>();
        axes.put("upper front", bolt(upperFrontInner(), upperFrontOuter()));
        axes.put("upper rear", bolt(upperRearInner(), upperRearOuter()));
        axes.put("spring link", new Vec3(0, 1, 0));
        axes.put("lower front", bolt(lowerFrontInner(), lowerFrontOuter()));
        axes.put("toe link", bolt(toeInner(), toeOuter()));
        return axes;
    }

    /** A bushed link's bolt: level, square to the link. */
    private Vec3 bolt(final Vec3 inner, final Vec3 outer) {
        return new Vec3(0, 1, 0).cross(outer.minus(inner)).unit();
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

    /** Ahead of the axle, the links' outer ends being behind. */
    @Override
    public Vec3 caliper() {
        return out(15, -1, 14.5);
    }

    @Override
    public Vec3 upperFrontInner() {
        return at(35.7, 8.9, 26.3);
    }

    @Override
    public Vec3 upperFrontOuter() {
        return out(13.5, 12.4, 8.9);
    }

    @Override
    public Vec3 upperRearInner() {
        return at(33.1, 9.2, 19.6);
    }

    @Override
    public Vec3 upperRearOuter() {
        return out(13.3, 11.5, -4.3);
    }

    @Override
    public Vec3 springInner() {
        return at(29.5, -15.8, -22);
    }

    @Override
    public Vec3 springOuter() {
        return out(8.5, -13.1, -7.9);
    }

    @Override
    public Vec3 lowerFrontInner() {
        return at(28.2, -10.3, 11.6);
    }

    @Override
    public Vec3 lowerFrontOuter() {
        return out(9.5, -12.7, 4);
    }

    @Override
    public Vec3 toeInner() {
        return at(32.1, 5.2, 10);
    }

    @Override
    public Vec3 toeOuter() {
        return out(9.6, 6.9, -10.9);
    }

    private Vec3 along(final double share) {
        return springInner().plus(springOuter().minus(springInner()).times(share));
    }

    @Override
    public Vec3 springSeat() {
        return along(SPRING);
    }

    @Override
    public Vec3 springTop() {
        final SpringShelf shelf = mounts().shelf();
        return new Vec3(shelf.out(), shelf.up(), shelf.along());
    }

    @Override
    public Vec3 damperFoot() {
        return along(DAMPER).plus(new Vec3(0, DAMPER_OVER, -DAMPER_BEHIND));
    }

    @Override
    public Vec3 damperTop() {
        final ArmBracket bracket = mounts().damper();
        return new Vec3(bracket.out(), bracket.up(), bracket.along());
    }

    @Override
    public Vec3 mountFront() {
        return sleeve(mounts().subframe().getFirst());
    }

    @Override
    public Vec3 mountBack() {
        return sleeve(mounts().subframe().getLast());
    }

    private Vec3 sleeve(final SubframeMount mount) {
        return new Vec3(mount.out(), mount.up(), mount.along());
    }

    private IndependentMounts mounts() {
        return frame.rearSuspension();
    }
}
