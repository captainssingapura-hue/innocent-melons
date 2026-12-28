package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.axles.Bent;
import melons.innocent.frame.axles.LeafLine;
import melons.innocent.frame.truck.spec.EyeHanger;
import melons.innocent.frame.truck.spec.SteerMounts;
import melons.innocent.frame.truck.spec.TruckFrame;

import java.util.Map;

/**
 * The points a truck's front axle is made to, on its right but where only its left has them. Its frame says where its
 * springs, its dampers and its steering gear are held, and its tyres how high it is; each spring lies level on it,
 * bent just as much as takes its front eye to its hanger, and its shackle is as long as is left behind.
 *
 * @param frame the frame it is under
 * @param axle  how big it is
 */
record SteerPoints(TruckFrame frame, SteerAxle axle) implements WheelEnd, LeafLine {

    /** How far in from its hub's face the wheel is turned round, on the carrier. */
    private static final double HUB = 21;

    /** How far round that lug is. */
    static final double LUG = 3.5;

    /** The long-bonneted tractor's, under {@code frame}. */
    SteerPoints(final TruckFrame frame) {
        this(frame, new SteerAxle());
    }

    SteerMounts mounts() {
        return frame.steer();
    }

    /** The place {@code x} out, {@code up} over the wheels' middles and {@code along} ahead of the axle. */
    Vec3 at(final double x, final double up, final double along) {
        return new Vec3(x, axle.tyre().radius() + up, along);
    }

    /** The middle of the king pin, as high as the wheel's. */
    Vec3 pin() {
        final double up = axle.tyre().radius();
        return at(axle.pins().ground() - Math.tan(Math.toRadians(axle.pins().lean())) * up, 0, 0);
    }

    /** The way it stands, up. */
    Vec3 upright() {
        return new Vec3(-Math.tan(Math.toRadians(axle.pins().lean())), 1,
                -Math.tan(Math.toRadians(axle.pins().caster()))).unit();
    }

    /** The place {@code up} along it from its middle. */
    Vec3 pin(final double up) {
        return pin().plus(upright().times(up));
    }

    /** The tie rod's ball. */
    Vec3 tie() {
        final SteerRods rods = axle.rods();
        return pin().plus(new Vec3(-rods.tieIn(), -rods.tieDown(), -rods.tie()));
    }

    /** The ball on the arm over the left carrier, on the left. */
    Vec3 arm() {
        return mirrored(pin().plus(new Vec3(-axle.rods().arm(), axle.rods().armUp(), 0)));
    }

    /** The end of the steering gear's shaft, on the left. */
    Vec3 shaft() {
        return new Vec3(-axle.rods().pitman(), mounts().gearUp(), mounts().gear());
    }

    /** The ball on its arm, hanging straight down. */
    Vec3 pitman() {
        return shaft().minus(new Vec3(0, axle.rods().hang(), 0));
    }

    /** The same place on the other side. */
    Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }

    /** The spring, as long ahead of its middle as reaches its hanger. */
    TaperLeaf spring() {
        final TaperLeaf any = axle.spring();
        final double curve = curve();
        return any.reaching(any.clamped() + Math.atan2(run(), 1 / curve - rise()) / curve);
    }

    @Override
    public double ahead() {
        return spring().ahead();
    }

    @Override
    public double behind() {
        return axle.spring().behind();
    }

    @Override
    public Bent standing() {
        return new Bent(main(), 0, curve(), axle.spring().clamped());
    }

    /** One over how round it is bent: enough to be level where it is clamped and go through its front eye. */
    private double curve() {
        return 2 * rise() / (run() * run() + rise() * rise());
    }

    private double run() {
        return frontEye().z() - main().z() - axle.spring().clamped();
    }

    private double rise() {
        return frontEye().y() - main().y();
    }

    /** The middle of its upper leaf, over the axle. */
    private Vec3 main() {
        return seat().plus(new Vec3(0, axle.spring().deep(), 0));
    }

    @Override
    public Vec3 seat() {
        return at(mounts().front().out(), -axle.beam().drop(), 0);
    }

    @Override
    public Vec3 frontEye() {
        return at(mounts().front());
    }

    @Override
    public Vec3 rearEye() {
        return standing().place(-behind(), 0);
    }

    @Override
    public Vec3 pivot() {
        return at(mounts().back());
    }

    private Vec3 at(final EyeHanger hanger) {
        return new Vec3(hanger.out(), hanger.up(), hanger.along());
    }

    @Override
    public Vec3 damperTop() {
        return new Vec3(mounts().damper().out(), mounts().damper().up(), mounts().damper().along());
    }

    @Override
    public Vec3 damperFoot() {
        return at(mounts().damper().out(), -axle.foot().under(), -axle.foot().behind());
    }

    @Override
    public Vec3 middle() {
        return at(0, 0, 0);
    }

    @Override
    public String called() {
        return "front ";
    }

    @Override
    public Vec3 wheel() {
        return at(axle.track() / 2, 0, 0);
    }

    @Override
    public Vec3 hub() {
        return hubFace().minus(new Vec3(HUB, 0, 0));
    }

    @Override
    public Vec3 disc() {
        return wheel().minus(new Vec3(axle.disc(), 0, 0));
    }

    @Override
    public Vec3 hubFace() {
        return wheel().plus(new Vec3(axle.hub().face(), 0, 0));
    }

    /** On the carrier's lug, in the middle of the pads' inside. */
    @Override
    public Vec3 caliper() {
        final double turn = Math.toRadians(axle.brake().turn());
        return disc().plus(new Vec3(-axle.brake().inboard() + axle.brake().inner() - LUG,
                axle.brake().in() * Math.sin(turn), axle.brake().in() * Math.cos(turn)));
    }

    /** It turns on its king pin and is held by nothing else. */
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
        return true;
    }
}
