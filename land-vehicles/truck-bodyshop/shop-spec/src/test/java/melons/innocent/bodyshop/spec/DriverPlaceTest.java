package melons.innocent.bodyshop.spec;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.seats.TruckSeatLines;
import melons.innocent.extended.seats.TruckSeatStand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where a truck's driver sits: as the report on drivers has it, and with room over their head and their knees. */
class DriverPlaceTest {

    private final CabInside inside = new CabInside(new SafetyCell());
    private final DriverPlace driver = inside.driver();

    /** The report's table 10, worked out by hand in millimetres for a wheel 172 behind the heel and 799 over it. */
    @Test
    void theHipsAndTheEyesWhereTheReportHasThem() {
        final Place hip = driver.heel().minus(driver.hip());
        final Place eye = driver.heel().minus(driver.eye());
        assertEquals(59.38, hip.along(), 0.01);
        assertEquals(-48.24, hip.up(), 0.01);
        assertEquals(59.74, eye.along(), 0.01);
        assertEquals(-115.13, eye.up(), 0.01);
    }

    /** What the standard for heavy trucks is made for: hips 405 to 530 mm over the heel, a wheel 450 to 560 mm. */
    @Test
    void sitsAsInAHeavyTruck() {
        final double high = driver.hip().up() - driver.heel().up();
        assertTrue(high > 40.5 && high < 53, "hips " + high + " up");
        final double round = 2 * inside.steering().wheel().round();
        assertTrue(round >= 45 && round <= 56, "a wheel of " + round);
    }

    @Test
    void hasRoomOverTheirHeadAndTheirKnees() {
        final double head = driver.eye().up() + 12.5;
        final double roof = inside.cell().across().arch().up() - 4;
        assertTrue(roof - head > 5 + 10, "a head's top " + (roof - head) + " under the roof, the seat 5 up");
        final Vec3 rim = inside.steering().at(0, 0, -inside.steering().wheel().round());
        final double thigh = driver.hip().up() + 9;
        assertTrue(rim.y() - thigh > 8, "the wheel " + (rim.y() - thigh) + " over their thighs");
    }

    /** An arm as long from pin to pin however high the seat rides, its upper pin always at one place in the frame. */
    @Test
    void theStandCarriesItLevel() {
        final TruckSeatStand stand = inside.seat().stand();
        final TruckSeatStand.Arm arm = stand.arm();
        final Vec3 foot = new Vec3(0, driver.heel().up() + arm.low(), driver.hip().along() + arm.front());
        final Vec3 top = new Vec3(0, -arm.high(), arm.front() - stand.back(0));
        for (double up = -5; up <= 5; up++) {
            final TruckSeatLines moved = inside.seat().moved(0, up);
            final Vec3 pin = new Vec3(0, moved.carried().y(), moved.carried().z()).plus(top);
            assertEquals(arm.length(), pin.minus(foot).length(), 0.02, "at " + up);
            assertTrue(Math.abs(moved.carried().z() - inside.seat().hip().z()) < 4, "at " + up);
        }
    }
}
