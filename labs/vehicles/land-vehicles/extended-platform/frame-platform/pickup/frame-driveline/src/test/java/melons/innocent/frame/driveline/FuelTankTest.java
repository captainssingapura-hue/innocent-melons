package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The light pickup's fuel tank: it holds what it should, with a little left for the fuel to swell; it weighs what an
 * empty one does; and it hangs no lower than keeps it off the ground.
 */
class FuelTankTest {

    /** The light pickup's middle tank, 26 gallons, in litres. */
    private static final double FULL = 98.4;
    private final FuelTank tank = new FuelTank(new PickupFrame());

    @Test
    void itHoldsWhatTheLightPickupsDoes() {
        final double litres = new Weighing().volume(tank.vessel().inside()) / 1000;
        assertTrue(litres > 1.02 * FULL && litres < 1.12 * FULL, "it holds " + litres);
    }

    @Test
    void emptyItIsOnlyItsWall() {
        final double kilograms = new Weighing().kilograms(tank.part());
        assertEquals(13, kilograms, 4);
    }

    @Test
    void itHangsClearOfTheGround() {
        final double low = tank.vessel().mesh().points().stream().mapToDouble(Vec3::y).min().orElseThrow();
        assertEquals(27, low, 0.1);
    }
}
