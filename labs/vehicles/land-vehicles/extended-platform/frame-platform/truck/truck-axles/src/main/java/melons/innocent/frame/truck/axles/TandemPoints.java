package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.Geared;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.TandemMounts;
import melons.innocent.frame.truck.spec.TruckFrame;

/**
 * The points one of a truck's driven rear axles is made to, on its right but where only its left has them. Its frame
 * says where its springs, its dampers and the rod across are held, and its tyres how high it is.
 *
 * @param frame  the frame it is under
 * @param mounts what that carries it by
 * @param axle   how big it is
 * @param first  whether it is the first of two, the turning for the second going through it
 */
record TandemPoints(TruckFrame frame, TandemMounts mounts, TandemAxle axle, boolean first) {

    /** The one {@code mounts} carries under {@code frame}. */
    TandemPoints(final TruckFrame frame, final TandemMounts mounts) {
        this(frame, mounts, mounts.axle() > frame.axles().getLast());
    }

    private TandemPoints(final TruckFrame frame, final TandemMounts mounts, final boolean first) {
        this(frame, mounts, new TandemAxle(first), first);
    }

    String called() {
        return mounts.called();
    }

    /** The place {@code x} out, {@code up} over the wheels' middles and {@code along} ahead of the axle. */
    Vec3 at(final double x, final double up, final double along) {
        return new Vec3(x, axle.tyre().radius() + up, mounts.axle() + along);
    }

    /** The middle of the inner wheel, and of the outer. */
    Vec3 inner() {
        return at((axle.track() - axle.twins()) / 2, 0, 0);
    }

    Vec3 outer() {
        return at((axle.track() + axle.twins()) / 2, 0, 0);
    }

    /** Where the inner wheel's face lies on the hub, the outer one's on that, and the shaft's flange on its end. */
    Vec3 face() {
        return inner().plus(out(axle.hub().by().face()));
    }

    Vec3 between() {
        return at(axle.track() / 2, 0, 0);
    }

    Vec3 end() {
        return inner().plus(out(axle.end()));
    }

    /** Where the housing's arm ends and the hub's bearings begin. */
    Vec3 hub() {
        return at(axle.box().end(), 0, 0);
    }

    Vec3 disc() {
        return inner().minus(out(axle.disc()));
    }

    /** On the plate the caliper is bolted to, in the middle of the pads' inside. */
    Vec3 caliper() {
        final double turn = Math.toRadians(axle.brake().turn());
        return new Vec3(axle.box().end(), disc().y() + axle.brake().in() * Math.sin(turn),
                disc().z() + axle.brake().in() * Math.cos(turn));
    }

    /** What the leaf is hinged on. */
    Vec3 eye() {
        return new Vec3(mounts.hanger().out(), mounts.hanger().up(), mounts.hanger().along());
    }

    /** What the leaves stand on, on the axle. */
    Vec3 seat() {
        return at(mounts.hanger().out(), axle.box().half() + TrailingLeaf.PAD, 0);
    }

    /** What the air spring stands on, on the leaf; and what it pushes up on. */
    Vec3 base() {
        return at(mounts.shelf().out(), axle.leaf().base(seat().y() - at(0, 0, 0).y()),
                mounts.shelf().along() - mounts.axle());
    }

    Vec3 shelf() {
        return new Vec3(mounts.shelf().out(), frame.ground() - 0.02
                - frame.thick().of(new FrameParts.SpringSeat()), mounts.shelf().along());
    }

    Vec3 damperFoot() {
        return at(mounts.damper().out(), 0, axle.foot());
    }

    Vec3 damperTop() {
        return new Vec3(mounts.damper().out(), mounts.damper().up(), mounts.damper().along());
    }

    /** Where the rod across is hinged on the frame, on the left; and on the axle, level with that, on the right. */
    Vec3 rodHeld() {
        return new Vec3(-mounts.rod().out(), mounts.rod().up(), mounts.rod().along());
    }

    Vec3 rodFoot() {
        return new Vec3(axle.rod(), mounts.rod().up(), mounts.rod().along());
    }

    /** Its gears: the first axle's turned backwards by those before them, so its crown wheel is on the other side. */
    Geared geared() {
        return new Geared(called(), at(0, 0, 0), axle.housing(), axle.gears(), axle.shaft().round(),
                axle.shaft().inner(), 1, -1, first ? 1 : -1);
    }

    /** The same place on the other side. */
    Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }

    private Vec3 out(final double far) {
        return new Vec3(far, 0, 0);
    }
}
