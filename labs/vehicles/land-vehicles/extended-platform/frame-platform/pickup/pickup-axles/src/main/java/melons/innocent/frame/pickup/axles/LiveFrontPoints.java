package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.frame.axles.Geared;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.frame.pickup.spec.LiveMounts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RodBracket;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The points a live front axle on coils is made to, on its right but where only one side has them. Its frame says where
 * its coils, its dampers, its radius arms and its Panhard rod are held, and its tyres how high it is.
 *
 * @param frame the frame it is under
 * @param axle  how big it is
 */
record LiveFrontPoints(PickupFrame frame, LiveFront axle) implements WheelEnd {

    /** How far past the hole its shaft goes through the middle of a wheel carrier's arm is, where it begins. */
    private static final double ROOT = 2.1;
    private static final double BOW = 0.9;
    private static final double CUT = 1.9;

    /** The heavy pickup's, under {@code frame}. */
    LiveFrontPoints(final PickupFrame frame) {
        this(frame, new LiveFront());
    }

    LiveMounts mounts() {
        return frame.suspension().live().orElseThrow(
                () -> new IllegalArgumentException(frame.size().title() + ": not made for a live front axle"));
    }

    /** Where its wheels are, said as an axle's behind is, with nothing between it and the front one. */
    RearWheel end() {
        return new RearWheel(0, axle.ends());
    }

    /** The axle's own middle, on the frame's. */
    Vec3 middle() {
        return end().at(0, 0, 0);
    }

    /** The middle of its case, to the left. */
    Vec3 gears() {
        return end().at(-axle.aside(), 0, 0);
    }

    /** How its gears lie there: the propeller shaft behind them, the pinion high. */
    Geared geared() {
        return new Geared(called(), gears(), axle.housing(), axle.drive().gears(), axle.drive().shaft().round(),
                axle.drive().shaft().inner(), -1, 1);
    }

    /** What the wheel is turned about, at its top. */
    Vec3 upperBall() {
        return end().out(axle.swivel().upperIn(), axle.swivel().up(), -axle.swivel().back());
    }

    Vec3 lowerBall() {
        return end().out(axle.swivel().lowerIn(), -axle.swivel().up(), axle.swivel().back());
    }

    /** The middle of the joint its shaft bends in: midway between the two, on the line the wheel is turned about. */
    Vec3 joint() {
        return lowerBall().plus(upperBall()).times(0.5);
    }

    /** The tie rod's end. */
    Vec3 tie() {
        return end().out(axle.linkage().tieIn(), -axle.linkage().tieUnder(), axle.linkage().tieAhead());
    }

    /** Where the drag link meets the tie rod. */
    Vec3 drag() {
        final Linkage by = axle.linkage();
        return end().out(by.dragIn(), by.dragOver() - by.tieUnder(), by.tieAhead());
    }

    /** The end of the steering gear's arm, straight ahead, on the left. */
    Vec3 pitman() {
        final Linkage by = axle.linkage();
        return new Vec3(-by.pitman(), frame.ground() + by.pitmanUp(), by.ahead());
    }

    /** Where its coil stands on it. */
    Vec3 seat() {
        return end().at(frame.suspension().tower().out(), axle.housing().perch(), frame.suspension().tower().along());
    }

    /** Where the coil's own seat is up against the tower. */
    Vec3 tower() {
        return new Vec3(frame.suspension().tower().out(), frame.suspension().tower().up(),
                frame.suspension().tower().along());
    }

    /** The coil's top. */
    Vec3 coil() {
        return tower().minus(new Vec3(0, axle.coil().under(), 0));
    }

    Vec3 damperTop() {
        return new Vec3(mounts().damper().out(), mounts().damper().up(), mounts().damper().along());
    }

    Vec3 damperFoot() {
        return end().at(axle.foot(), -axle.under(), mounts().damper().along());
    }

    /** Where a radius arm is fixed to it: ahead of its tube ({@code side} 1), behind it (-1), or midway (0). */
    Vec3 arm(final int side) {
        return end().at(axle.arm().out(), -axle.arm().under(), side * axle.arm().apart());
    }

    /** The arm's rear eye, in the frame's hanger. */
    Vec3 armEye() {
        final BoltHanger hanger = mounts().arm();
        return new Vec3(hanger.out(), hanger.up(), hanger.along());
    }

    /** The Panhard rod's eye on the axle, on the right. */
    Vec3 rod() {
        return end().at(axle.rod().out(), axle.rod().over(), mounts().rod().along());
    }

    /** Its eye on the frame, on the left. */
    Vec3 rodEye() {
        final RodBracket bracket = mounts().rod();
        return new Vec3(-bracket.out(), bracket.up(), bracket.along());
    }

    /** The same place on the other side. */
    Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }

    @Override
    public String called() {
        return "front ";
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

    /** Behind the axle, what steers it being ahead. */
    @Override
    public Vec3 caliper() {
        return end().caliper(1, -1);
    }

    @Override
    public Map<String, Vec3> carried() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("lower joint", lowerBall());
        named.put("upper joint", upperBall());
        named.put("tie rod", tie());
        return named;
    }

    /** The yoke's ball pins away from the axle, the tie rod's up. */
    @Override
    public Map<String, Vec3> axes() {
        final Map<String, Vec3> axes = new LinkedHashMap<>();
        axes.put("lower joint", new Vec3(0, -1, 0));
        axes.put("upper joint", new Vec3(0, 1, 0));
        axes.put("tie rod", new Vec3(0, 1, 0));
        return axes;
    }

    @Override
    public boolean forged() {
        return true;
    }

    @Override
    public boolean driven() {
        return true;
    }

    @Override
    public double through() {
        return axle.drive().shaft().hole();
    }

    @Override
    public double ring() {
        return axle.ends().ring();
    }

    /** Clear of the hole through it. */
    @Override
    public double root() {
        return through() + ROOT;
    }

    /** Clear of the axle's lower ball joint. */
    @Override
    public double cut() {
        return CUT;
    }

    /** Those to its ball joints bow out round the ends of the axle's yoke. */
    @Override
    public double bowed(final String link) {
        return link.endsWith("joint") ? BOW : 0;
    }

    @Override
    public double pinned() {
        return axle.swivel().pinned();
    }
}
