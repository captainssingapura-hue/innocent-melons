package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.axles.Bent;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.Geared;
import melons.innocent.frame.axles.LeafLine;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.frame.pickup.spec.LeafMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;

import java.util.Map;
import java.util.Optional;

/**
 * The points a live rear axle on leaf springs is made to, on its right. Its frame says where the springs are held and
 * its tyres how high the axle is; the spring between them lies level on the axle, bent just as much as takes its front
 * eye to its hanger, and its shackle is as long as is left behind.
 *
 * @param over what the frame it is under has over it
 * @param axle how big it is
 */
record LeafPoints(OverAxle over, LeafAxle axle) implements WheelEnd, LeafLine {

    /** The one that goes under {@code frame}. */
    LeafPoints(final PickupFrame frame) {
        this(new OverAxle(frame), new SizedAxle(frame.size()).leaf());
    }

    LeafMounts mounts() {
        return over.mounts();
    }

    /** Where its wheels are. */
    RearWheel end() {
        return new RearWheel(mounts().axle(), axle.ends());
    }

    /** The spring, as long ahead of its middle as reaches its hanger. */
    LeafSpring spring() {
        final LeafSpring any = axle.pack();
        return any.reaching(any.clamped() + Math.atan2(run(any), 1 / curve() - rise(any)) / curve());
    }

    @Override
    public double ahead() {
        return spring().ahead();
    }

    @Override
    public double behind() {
        return axle.pack().behind();
    }

    /** How it lies, standing. */
    @Override
    public Bent standing() {
        return new Bent(main(axle.pack()), 0, curve(), axle.pack().clamped());
    }

    /** One over how round it is bent: round enough to be level where it is clamped and go through its front eye. */
    private double curve() {
        final LeafSpring any = axle.pack();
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
    @Override
    public Vec3 seat() {
        return end().at(mounts().front().out(), axle.housing().perch(), 0);
    }

    @Override
    public Vec3 frontEye() {
        return at(mounts().front());
    }

    @Override
    public Vec3 rearEye() {
        return standing().place(-spring().behind(), 0);
    }

    /** Where the shackle swings from. */
    @Override
    public Vec3 pivot() {
        return at(mounts().back());
    }

    @Override
    public Vec3 damperTop() {
        return at(mounts().damper());
    }

    /** Behind the axle's tube or ahead of it, under its middle. */
    @Override
    public Vec3 damperFoot() {
        return end().at(mounts().damper().out(), -axle.foot(), -axle.behind());
    }

    /** The axle's own middle, on the frame's. */
    @Override
    public Vec3 middle() {
        return end().at(0, 0, 0);
    }

    /** Its gears and its shafts, if they are drawn. */
    Optional<FullFloat> drive() {
        return axle.drive();
    }

    /** How its gears lie at its middle, as big as {@code drive} says: the propeller shaft ahead, the pinion low. */
    Geared geared(final FullFloat drive) {
        return new Geared(called(), middle(), axle.housing(), drive.gears(), drive.round(), drive.inner(), 1, -1);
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
        return end().middle();
    }

    @Override
    public Vec3 hub() {
        return end().hub();
    }

    @Override
    public Vec3 disc() {
        return end().disc();
    }

    @Override
    public Vec3 hubFace() {
        return end().face();
    }

    @Override
    public Vec3 caliper() {
        return end().caliper();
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

    @Override
    public boolean driven() {
        return drive().isPresent();
    }

    @Override
    public double ring() {
        return axle.ends().ring();
    }
}
