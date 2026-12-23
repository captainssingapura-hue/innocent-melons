package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.spec.BoltHanger;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.frame.spec.PickupFrame;

import java.util.Map;

/**
 * The points the light pickup's live rear axle is made to, on its right. Its frame says where the springs are held and
 * its tyres how high the axle is; the spring between them lies level on the axle, bent just as much as takes its front
 * eye to its hanger, and its shackle is as long as is left behind.
 *
 * @param frame the frame it is under
 * @param end   where its wheels are
 */
record LeafPoints(PickupFrame frame, RearWheel end) implements WheelEnd {

    /** How round the axle's tubes are, and how far over its middle the springs stand on it. */
    static final double TUBE = 4.2;
    static final double PERCH = 4.8;

    /** Under the light pickup. */
    LeafPoints(final PickupFrame frame) {
        this(frame, new RearWheel(frame));
    }

    LeafMounts mounts() {
        if (frame.rearSuspension() instanceof final LeafMounts mounts) {
            return mounts;
        }
        throw new IllegalArgumentException("a frame made for " + frame.kind() + ", not for leaf springs");
    }

    /** The spring, as long ahead of its middle as reaches its hanger. */
    LeafSpring spring() {
        final LeafSpring any = new LeafSpring(0);
        return new LeafSpring(any.clamped() + Math.atan2(run(any), 1 / curve() - rise(any)) / curve());
    }

    /** How it lies, standing. */
    Bent standing() {
        return new Bent(main(new LeafSpring(0)), 0, curve(), new LeafSpring(0).clamped());
    }

    /** One over how round it is bent: round enough to be level where it is clamped and go through its front eye. */
    private double curve() {
        final LeafSpring any = new LeafSpring(0);
        final double run = run(any);
        final double rise = rise(any);
        return 2 * rise / (run * run + rise * rise);
    }

    private double run(final LeafSpring any) {
        return frontEye().z() - main(any).z() - any.clamped();
    }

    private double rise(final LeafSpring any) {
        return frontEye().y() - main(any).y();
    }

    /** The middle of its longest leaf, over the axle. */
    private Vec3 main(final LeafSpring any) {
        return seat().plus(new Vec3(0, any.deep(), 0));
    }

    /** Where the spring stands on the axle. */
    Vec3 seat() {
        return end.at(mounts().front().out(), PERCH, 0);
    }

    Vec3 frontEye() {
        return at(mounts().front());
    }

    Vec3 rearEye() {
        return standing().place(-spring().behind(), 0);
    }

    /** Where the shackle swings from. */
    Vec3 pivot() {
        return at(mounts().back());
    }

    Vec3 damperTop() {
        return at(mounts().damper());
    }

    /** Behind the axle's tube, under its middle. */
    Vec3 damperFoot() {
        return end.at(mounts().damper().out(), -6, -10);
    }

    /** The axle's own middle, on the frame's. */
    Vec3 middle() {
        return end.at(0, 0, 0);
    }

    private Vec3 at(final BoltHanger hanger) {
        return new Vec3(hanger.out(), hanger.up(), hanger.along());
    }

    @Override
    public String called() {
        return "rear ";
    }

    @Override
    public Vec3 wheel() {
        return end.middle();
    }

    @Override
    public Vec3 hub() {
        return end.hub();
    }

    @Override
    public Vec3 disc() {
        return end.disc();
    }

    @Override
    public Vec3 hubFace() {
        return end.face();
    }

    @Override
    public Vec3 caliper() {
        return end.caliper();
    }

    /** No link meets it: it is bolted to the axle. */
    @Override
    public Map<String, Vec3> carried() {
        return Map.of();
    }

    @Override
    public Map<String, Vec3> axes() {
        return Map.of();
    }

    @Override
    public boolean forged() {
        return false;
    }
}
