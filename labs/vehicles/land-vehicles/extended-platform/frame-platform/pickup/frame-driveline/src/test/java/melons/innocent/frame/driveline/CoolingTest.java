package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What cools the light pickup's engine: the radiator as big as a light pickup's; and its hoses from neck to neck, as
 * wide as they should be all along.
 */
class CoolingTest {

    private final EngineInFrame engine = new EngineInFrame(new PickupFrame());
    private final Cooling cooling = new Cooling(engine);

    @Test
    void itsRadiatorAsWideAsSoldAndOverTheRails() {
        final Radiator radiator = cooling.radiator();
        final PickupFrame frame = engine.frame();
        assertEquals(88, 2 * radiator.size().half(), 0.6);
        assertTrue(radiator.bottom() > frame.upright().at(radiator.middle().z()).far() + 3, "over the rails");
        final Part tanks = radiator.tanks();
        assertEquals(0, tanks.point("in").at().plus(radiator.middle()).minus(radiator.inlet().at()).length(), 1e-9);
    }

    @Test
    void aboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        final Radiator radiator = cooling.radiator();
        final double all = weighing.kilograms(radiator.core()) + weighing.kilograms(radiator.tanks());
        assertTrue(all > 3 && all < 8, "without its fins or its water: " + all);
    }

    @Test
    void itsHosesNotKinked() {
        for (final Part hose : List.of(cooling.upper().part(), cooling.lower().part())) {
            final Vec3 along = hose.point("radiator").at().minus(hose.point("engine").at());
            assertTrue(along.z() > 15 && Math.abs(along.x()) > 30, hose.name() + " " + along);
        }
    }
}
