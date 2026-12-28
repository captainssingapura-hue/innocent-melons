package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.AccessoryParts;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What cools the heavy pickup's engine: its radiator as big as its listing; its one fan clear of the shroud though the
 * engine rocks; and one of each thing its belts turn.
 */
class HeavyCoolingTest {

    private static final double INCH = 2.54;

    private final HeavyDriven driven = new HeavyDriven(new RollingFrame(new PickupFrame(FrameSize.HEAVY)));
    private final HeavyCooling cooling = new HeavyCooling(driven.engine());

    @Test
    void itsRadiatorAsBigAsItsListingAndOverTheRails() {
        final Radiator radiator = cooling.radiator();
        assertEquals(29.4, 2 * radiator.size().half() / INCH, 0.1);
        assertEquals(26.5, radiator.size().high() / INCH, 0.1);
        assertTrue(radiator.bottom() > driven.rolling().frame().upright().at(radiator.middle().z()).far() + 3);
        assertTrue(radiator.inlet().at().x() < 0 && radiator.outlet().at().x() > 0, "in on the left, out on the right");
        assertTrue(radiator.inlet().at().y() > radiator.outlet().at().y() + 45, "in high, out low");
    }

    /** By more than the engine rocks. */
    @Test
    void itsFanClearOfItsShroudAndWithinItsCore() {
        final Vec3 middle = cooling.fan().middle();
        final double ring = cooling.shroud().ring();
        final double reach = cooling.fan().fan().form().points().stream()
                .mapToDouble(p -> Math.hypot(p.x() - middle.x(), p.y() - middle.y())).max().orElseThrow();
        assertTrue(ring - reach > 1.4, "clear by " + (ring - reach));
        final Radiator radiator = cooling.radiator();
        final double up = Math.abs(middle.y() - radiator.middle().y());
        assertTrue(up + ring < radiator.size().high() / 2 && ring < radiator.size().half(), "no wider than the core");
    }

    @Test
    void oneOfEachAndNoneOfTheLightOnes() {
        final var kinds = driven.assembled().placed().keySet().stream().flatMap(p -> p.part().kind().stream()).toList();
        for (final var one : Stream.of(new AccessoryParts.PowerSteeringPump(), new AccessoryParts.BeltAlternator(),
                new AccessoryParts.ClimateCompressor(), new AccessoryParts.CrankPulley(), new ServiceParts.FanClutch(),
                new ServiceParts.CoolingFan(), new ServiceParts.RadiatorCore()).toList()) {
            assertEquals(1, kinds.stream().filter(one::equals).count(), one.toString());
        }
        assertEquals(2, kinds.stream().filter(new AccessoryParts.AccessoryBelt()::equals).count());
    }

    @Test
    void eachAboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        assertEquals(4.5, weighing.kilograms(cooling.fan().clutch()), 1.5);
        final Radiator radiator = cooling.radiator();
        final double all = weighing.kilograms(radiator.core()) + weighing.kilograms(radiator.tanks());
        assertTrue(all > 3.5 && all < 9, "without its fins or its water: " + all);
    }
}
