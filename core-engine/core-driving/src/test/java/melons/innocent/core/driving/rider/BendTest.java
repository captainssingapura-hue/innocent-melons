package melons.innocent.core.driving.rider;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Drawn;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.balance.Balanced;
import org.junit.jupiter.api.Test;

/** A bend ridden by the rider at every speed from walking to its fastest, with no jump in lean or turning. */
class BendTest {

    @Test
    void aBendIsRiddenAtEverySpeedWithinItsEdgesAndNoJumpInLeanOrTurning() {
        final Sampled course = new Drawn(40).course();
        for (final double fastest : new double[] {2, 5, 10, 15, 20, 25, 30, 40}) {
            final List<Balanced> ridden = new Ride(course, fastest).ridden();
            double jump = 0;
            double leaned = 0;
            double away = 0;
            double top = 0;
            for (int k = 1; k < ridden.size(); k++) {
                final Balanced one = ridden.get(k);
                jump = Math.max(jump, Math.abs(one.own().yaw() - ridden.get(k - 1).own().yaw()));
                leaned = Math.max(leaned, Math.abs(one.own().lean() - ridden.get(k - 1).own().lean()));
                away = Math.max(away, Math.abs(one.own().aside()));
                top = Math.max(top, one.speed());
                assertTrue(one.own().aside() <= one.lie().rightmost(one.bike().reach()) + 1e-9
                        && one.own().aside() >= one.lie().leftmost(one.bike().reach()) - 1e-9,
                        "off the road at " + fastest + " m/s");
            }
            System.out.println(String.format(Locale.ROOT, "no faster than %4.1f m/s: fastest %5.2f, the most yaw"
                    + " changes in a tick %.4f rad/s, lean %.4f rad, furthest off its line %.2f m, %d ticks",
                    fastest, top, jump, leaned, away, ridden.size()));
            assertTrue(ridden.getLast().own().along() >= course.length() - 0.5, "the road ridden to its end");
            assertTrue(leaned <= ridden.getFirst().bike().fastest() / Ride.RATE + 1e-9, "the lean jumped");
            assertTrue(jump < 0.05, "the turning jumped by " + jump + " in a tick at " + fastest);
            assertTrue(away < course.at(0).left(), "it strayed " + away + " m off its line at " + fastest);
        }
    }
}
