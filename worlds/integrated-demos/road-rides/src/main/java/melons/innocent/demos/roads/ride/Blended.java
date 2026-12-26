package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.balance.Balanced;

/**
 * The motorcycle's last two steps, to be drawn between.
 *
 * @param before the step before the last
 * @param now    the last
 */
record Blended(Balanced before, Balanced now) {

    /** Under this speed, in metres a second, its bars are turned as if it went this fast. */
    private static final double SLOWEST = 0.3;

    /** It {@code blend} of the way on from {@code before}. */
    Shown shown(final double blend) {
        final Vec3 one = new Vec3(before.going().at().across(), before.going().at().up(), before.going().at().along());
        final Vec3 other = new Vec3(now.going().at().across(), now.going().at().up(), now.going().at().along());
        final double heading = before.going().heading() + Math.IEEEremainder(now.going().heading() - before.going()
                .heading(), 360) * blend;
        return new Shown(one.plus(other.minus(one).times(blend)), heading, between(before.own().lean(), now.own()
                .lean(), blend) * now.bike().shown(), Math.atan(now.lie().climb()), bars(), between(before.going()
                        .rolled(), now.going().rolled(), blend));
    }

    private double between(final double one, final double other, final double blend) {
        return one + (other - one) * blend;
    }

    /** How far its bars turn for how it turns: as far as a wheelbase turning so would, the wrong way at a turn-in. */
    private double bars() {
        final double most = now.bike().lock();
        return Math.toDegrees(Math.clamp(Math.atan(now.own().yaw() * now.bike().wheelbase() / Math.max(now.speed(),
                SLOWEST)), -most, most));
    }
}
