package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Slope;

/**
 * The car's last two steps, to be drawn between.
 *
 * @param before the step before the last
 * @param now    the last
 * @param keyed  what its driver asked of it at the one
 * @param keys   and at the other
 */
record CarBlended(Gripped before, Gripped now, CarKeys keyed, CarKeys keys) {

    private static final double CM = 100;

    /** It {@code blend} of the way on from {@code before}. */
    CarShown shown(final double blend) {
        final Vec3 one = new Vec3(before.going().at().across(), before.going().at().up(), before.going().at().along());
        final Vec3 other = new Vec3(now.going().at().across(), now.going().at().up(), now.going().at().along());
        final double heading = before.going().heading() + Math.IEEEremainder(now.going().heading() - before.going()
                .heading(), 360) * blend;
        final Slope slope = now.slope();
        return new CarShown(one.plus(other.minus(one).times(blend)), heading, slope.climb(), slope.bank(), between(
                before.own().roll(), now.own().roll(), blend), between(before.own().pitch(), now.own().pitch(), blend),
                now.travel().heave() * CM, between(keyed.pointed(before), keys.pointed(now), blend), between(
                before.going().rolled(), now.going().rolled(), blend));
    }

    private double between(final double one, final double other, final double blend) {
        return one + (other - one) * blend;
    }
}
