package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The heavy pickup's fuel tank: it holds what its truck's does, weighs what its wall does, and hangs by its straps
 * about as low as its axle does. That it is clear of all round it is seen with the rest, {@link HeavyDrivenTest}.
 */
class HeavyTankTest {

    /** Its truck's with that engine, 34 gallons, in litres. */
    private static final double FULL = 128.7;
    private final HeavyTank tank = new HeavyTank(new PickupFrame(FrameSize.HEAVY));

    @Test
    void itHoldsWhatItsTrucksDoes() {
        final double litres = new Weighing().volume(tank.vessel().inside()) / 1000;
        assertTrue(litres > 1.02 * FULL && litres < 1.12 * FULL, "it holds " + litres);
    }

    @Test
    void emptyItIsOnlyItsWallAndItsStraps() {
        assertEquals(15, new Weighing().kilograms(tank.part()), 3);
        assertEquals(1.5, new Weighing().kilograms(tank.straps()), 0.4);
    }

    @Test
    void itHangsClearOfTheGround() {
        final double low = tank.vessel().mesh().points().stream().mapToDouble(Vec3::y).min().orElseThrow();
        assertEquals(26.3, low, 0.2);
    }
}
