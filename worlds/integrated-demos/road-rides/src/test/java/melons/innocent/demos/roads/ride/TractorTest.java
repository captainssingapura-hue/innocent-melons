package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;
import melons.innocent.parts.core.PartAt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/** The road tractor as the road's car: its wheels steered, turning and left on the road, and its diesel moving it. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TractorTest {

    private static final double STEP = 1.0 / Ridable.RATE;
    private static final double FALLS = 9.81;

    private final Tractor tractor = new Tractor();
    private final AtWheels wheels = tractor.wheels();

    private PartAt part(final String said) {
        return tractor.built().placed().keySet().stream().filter(p -> p.said().equals(said)).findFirst()
                .orElseThrow(() -> new AssertionError("no " + said));
    }

    private Vec3 turned(final Mat4 by, final Vec3 way) {
        return new Vec3(by.at(0, 0) * way.x() + by.at(0, 1) * way.y() + by.at(0, 2) * way.z(),
                by.at(1, 0) * way.x() + by.at(1, 1) * way.y() + by.at(1, 2) * way.z(),
                by.at(2, 0) * way.x() + by.at(2, 1) * way.y() + by.at(2, 2) * way.z());
    }

    /** How far to the right of ahead what was ahead points, in degrees. */
    private double pointed(final String said, final double steer) {
        final Vec3 ahead = turned(wheels.moved(steer, 0).apply(part(said)), new Vec3(0, 0, 1));
        return Math.toDegrees(Math.atan2(ahead.x(), ahead.z()));
    }

    @Test
    void itsFrontWheelsTurnAsAskedTheInnerOneMore() {
        for (final double steer : new double[] {-38, -12, 0, 3.3, 20, 38}) {
            final double right = pointed("right front wheel", steer);
            final double left = pointed("left front wheel", steer);
            assertEquals(steer, (right + left) / 2, 0.3);
            assertTrue(steer >= 0 ? right >= left - 1e-6 : left <= right + 1e-6, "the inner one more: " + right + ", "
                    + left);
            assertEquals(0, pointed("right first rear inner wheel", steer), 1e-9);
        }
        assertTrue(tractor.riding().steered().most() > Math.toDegrees(tractor.car().lock()), "its rods let it");
    }

    @Test
    void itsWheelsRollAsFarAsItGoes() {
        final double quarter = Math.PI / 2 * tractor.riding().middles().getFirst().y();
        for (final String wheel : List.of("right front wheel", "left second rear outer wheel", "right first rear hub")) {
            final Vec3 top = turned(wheels.moved(0, quarter).apply(part(wheel)), new Vec3(0, 1, 0));
            assertEquals(1, top.z(), 1e-6, wheel + "'s top goes ahead");
        }
    }

    @Test
    void itsAxlesStayOnTheRoadAsItsCabRolls() {
        for (final String down : List.of("right front tyre", "left second rear outer tyre", "first rear axle housing")) {
            assertTrue(wheels.stays(part(down)), down);
        }
        for (final String up : List.of("steering wheel rim", "battery box")) {
            assertTrue(!wheels.stays(part(up)), up);
        }
    }

    @Test
    void itsDriverSitsOnTheLeftBehindItsWheel() {
        final Vec3 eyes = tractor.eyes().ahead();
        final Vec3 rim = tractor.built().at(part("steering wheel rim"));
        assertTrue(eyes.x() < -40 && eyes.y() > rim.y() && eyes.z() < rim.z(), eyes + ", its wheel at " + rim);
    }

    @Test
    void whatIsClosedInIsLeftOut() {
        assertTrue(tractor.built().placed().keySet().stream().map(PartAt::said).noneMatch(s -> s.contains("piston ")
                || s.contains("crankshaft") || s.contains("splitter gear")), "seen by nobody");
        part("Diesel six block");
        part("Truck gearbox main case");
    }

    @Test
    void itPullsAwayAndHoldsAGearUpAHill() {
        assertEquals(tractor.car().mass(), tractor.vehicle().road().mass());
        for (final double slope : new double[] {0, 0.08, 0.12}) {
            Drive drive = tractor.drive();
            double speed = 0;
            int changes = 0;
            for (int k = 0; k < 90 * Ridable.RATE; k++) {
                final Pulled pulled = drive.pulled(speed, new Told(1, 0, 0), STEP);
                changes += k > 60 * Ridable.RATE && !pulled.drive().gear().equals(drive.gear()) ? 1 : 0;
                drive = pulled.drive();
                speed = Math.max(0, speed + (pulled.pull() - FALLS * slope / Math.sqrt(1 + slope * slope)) * STEP);
            }
            assertTrue(speed * 3.6 > 80 && changes <= 1, slope + ": " + speed * 3.6 + " km/h, " + changes);
        }
    }
}
