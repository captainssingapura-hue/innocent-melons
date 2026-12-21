package melons.innocent.core.driving.rider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Drawn;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.balance.Balanced;
import org.junit.jupiter.api.Test;

/** A motorcycle sits as its road lies: a banked bend asks less lean of it on the road, and it climbs as the road does. */
class LyingTest {

    @Test
    void aBendBankedForItsSpeedIsRiddenNearlyUprightOnTheRoadWhereAFlatOneLeansIt() {
        final double radius = 50;
        final double tilt = 0.1;
        final double speed = Math.sqrt(tilt * 9.81 * radius);
        final double banked = middle(new Ride(new Drawn(200, radius, Math.PI, 7, tilt, 0).course(), speed).ridden());
        final double flat = middle(new Ride(new Drawn(200, radius, Math.PI, 7, 0, 0).course(), speed).ridden());
        System.out.println(String.format(Locale.ROOT, "at %.1f m/s round %.0f m: on the road %.2f degrees banked"
                + " %.1f%%, %.2f flat", speed, radius, banked, tilt * 100, flat));
        assertTrue(Math.abs(banked) < 1, "banked for its speed, it leans " + banked + " degrees on the road");
        assertEquals(Math.toDegrees(Math.atan(speed * speed / (9.81 * radius))), flat, 0.5);
    }

    @Test
    void onAClimbItIsAlwaysAsHighAsTheRoadUnderItWhereverItIsAcrossIt() {
        final List<Balanced> ridden = new Ride(new Drawn(300, 100, 0.0001, 7, 0, 0.08).course(), 25).ridden();
        for (final Balanced one : ridden) {
            final Lie lie = one.lie();
            assertEquals(lie.up(one.own().aside()) * 100, one.going().at().up(), 1e-6);
        }
        assertTrue(ridden.getLast().going().at().up() > 0.079 * 600 * 100, "it climbed as the road does");
    }

    /** How far it leans on the road, in degrees, in the middle of the bend. */
    private double middle(final List<Balanced> ridden) {
        final Balanced half = ridden.stream().filter(one -> one.own().along() > 200 + 50 * Math.PI / 2).findFirst()
                .orElseThrow();
        return Math.toDegrees(half.leanOnTheRoad());
    }
}
