package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.stores.Tank;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the truck runs on: its tanks holding what they are listed for and its brakes want; all of it clear of the
 * ground, of the wheels however the front ones are turned, no further out than those, and its batteries clear of the
 * shaft.
 */
class TruckTanksTest {

    private static final double GALLON = 3.785;
    private static final double CUBIC_INCH = 0.016387;
    private final DrivenTruck truck = new DrivenTruck();
    private final TruckTanks tanks = truck.tanks();
    private final Map<PartAt, Vec3> placed = truck.assembled().placed();

    /** Filled to nineteen twentieths, as a tank is. */
    @Test
    void theDieselAndTheFluidAsMuchAsIsListed() {
        assertEquals(120, 0.95 * tanks.diesel().litres() / GALLON, 3);
        assertEquals(23, 0.95 * tanks.fluid().litres() / GALLON, 4);
    }

    /** Twelve times what its brakes' chambers take: two of type 20 and four of type 30, 54 and 89 cubic inches. */
    @Test
    void asMuchAirAsItsBrakesWant() {
        final double wanted = 12 * (2 * 54 + 4 * 89) * CUBIC_INCH;
        final double held = tanks.air().stream().mapToDouble(Tank::litres).sum();
        assertTrue(held > wanted && held < 1.1 * wanted, held + " of " + wanted);
    }

    @Test
    void allOfItClearOfTheGroundAndTheWheelsAndNoFurtherOut() {
        final double out = most(one("right front tyre"), Vec3::x);
        final PartAt tyre = one("left front tyre");
        final Vec3 pin = placed.get(one("left front king pin"));
        final double reach = tyre.shape().form().points().stream().map(p -> p.plus(placed.get(tyre)))
                .mapToDouble(p -> Math.hypot(p.x() - pin.x(), p.z() - pin.z())).max().orElseThrow();
        for (final PartAt part : placed.keySet().stream().filter(p -> p.part().group() == Group.FUEL).toList()) {
            assertTrue(least(part, Vec3::y) > 28, part.said() + " " + least(part, Vec3::y));
            assertTrue(Math.max(most(part, Vec3::x), -least(part, Vec3::x)) < out, part.said() + " out");
            assertTrue(pin.z() - reach - most(part, Vec3::z) > 15, part.said() + " behind the front wheel");
            assertTrue(least(part, Vec3::z) > most(one("right first rear outer tyre"), Vec3::z) + 30, part.said());
        }
    }

    /** The shaft comes up with the axle, by half as much there at most. */
    @Test
    void theBatteriesOverTheShaftAndUnderATrailer() {
        final double shaft = most(one("main propeller shaft"), Vec3::y);
        final PartAt bearer = one("battery bearer 1");
        assertTrue(least(one(TruckBatteries.BOX), Vec3::y) > shaft + 6);
        assertTrue(least(bearer, Vec3::z) < tanks.batteries().box().orElseThrow().foot().z() + 30);
        assertTrue(most(one(TruckBatteries.BOX + "'s lid"), Vec3::y) < 118);
    }

    @Test
    void fourBatteriesEachWithItsPlates() {
        assertEquals(4, placed.keySet().stream().filter(p -> p.part().is(new ServiceParts.BatteryCase())).count());
        final double lead = placed.keySet().stream().filter(p -> p.part().is(new ServiceParts.Batteries()))
                .mapToDouble(p -> new Weighing().kilograms(p.part())).sum();
        assertTrue(lead > 120 && lead < 160, "kg " + lead);
    }

    /** A tank an eighth of an inch thick of aluminium. */
    @Test
    void anEmptyDieselTankLight() {
        final double kilograms = new Weighing().kilograms(one("right diesel tank").part());
        assertTrue(kilograms > 25 && kilograms < 40, "kg " + kilograms);
        assertEquals(List.of(1, 1), List.of(count("right diesel tank straps"), count("left diesel tank straps")));
    }

    private int count(final String said) {
        return (int) placed.keySet().stream().filter(p -> p.said().equals(said)).count();
    }

    private PartAt one(final String said) {
        return placed.keySet().stream().filter(p -> p.said().equals(said)).findFirst().orElseThrow();
    }

    private double most(final PartAt part, final ToDoubleFunction<Vec3> way) {
        return part.shape().form().points().stream().map(p -> p.plus(placed.get(part))).mapToDouble(way).max()
                .orElseThrow();
    }

    private double least(final PartAt part, final ToDoubleFunction<Vec3> way) {
        return -most(part, p -> -way.applyAsDouble(p));
    }
}
