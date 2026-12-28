package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.PickupFrame;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How the front axle moves: as it was made when nothing is asked of it; everything rigid still so wherever it goes; the
 * wheel keeping its toe as it goes up and down, and leaning in as it goes up; and turned by the rack, the wheel on the
 * inside of the bend the further.
 */
class FrontTravelTest {

    private final FrontPoints points = new FrontPoints(new PickupFrame());
    private final FrontTravel travel = new FrontTravel(points);

    @Test
    void asItWasMadeWhenNothingIsAskedOfIt() {
        final FrontTravel.Pose still = travel.at(0, 0);
        assertEquals(0, still.wheel().of(points.wheel()).minus(points.wheel()).length(), 1e-6);
        assertEquals(0, still.leaned(), 1e-6);
        assertEquals(0, still.turned(), 1e-6);
        assertEquals(points.damperTop().minus(points.damperFoot()).length(), still.damper(), 1e-6);
    }

    @Test
    void everyJointStillMeetsWhereverItGoes() {
        for (double up = -10; up <= 10; up += 5) {
            for (double rack = -FrontPoints.LOCK; rack <= FrontPoints.LOCK; rack += FrontPoints.LOCK / 2) {
                final FrontTravel.Pose pose = travel.at(up, rack);
                assertEquals(up, pose.wheel().of(points.wheel()).y() - points.wheel().y(), 1e-6);
                near(pose.lower().of(points.lowerBall()), pose.wheel().of(points.lowerBall()));
                near(pose.upper().of(points.upperBall()), pose.wheel().of(points.upperBall()));
                points.lowerHinge().forEach(b -> near(b, pose.lower().of(b)));
                points.upperHinge().forEach(b -> near(b, pose.upper().of(b)));
                assertEquals(points.tieRodOuter().minus(points.rackEnd()).length(), pose.wheel()
                        .of(points.tieRodOuter()).minus(points.rackEnd()).minus(new Vec3(rack, 0, 0)).length(), 1e-6);
                assertEquals(1, pose.wheel().right().cross(pose.wheel().up()).dot(pose.wheel().ahead()), 1e-9);
            }
        }
    }

    @Test
    void theWheelKeepsItsToeAndLeansInAsItGoesUp() {
        for (double up = -8; up <= 8; up += 1) {
            assertEquals(0, travel.at(up, 0).turned(), 0.25, "toe at " + up);
        }
        assertEquals(2.1, travel.at(8, 0).leaned(), 0.3);
        assertTrue(Math.abs(travel.at(-8, 0).leaned()) < 1, "and hardly either way as it goes down");
        assertTrue(travel.at(10, 0).damper() < 45.5 && travel.at(-10, 0).damper() > 55.5, "the damper with it");
    }

    @Test
    void turnedByTheRackTheInnerWheelTheFurther() {
        final double inner = travel.at(0, FrontPoints.LOCK).turned();
        final double outer = -travel.at(0, -FrontPoints.LOCK).turned();
        assertTrue(inner > outer + 0.5, inner + " and " + outer);
        assertEquals(30, (inner + outer) / 2, 1.5);
    }

    private void near(final Vec3 a, final Vec3 b) {
        assertEquals(0, a.minus(b).length(), 1e-6);
    }
}
