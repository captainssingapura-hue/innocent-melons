package melons.innocent.frame.truck;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.ChargePipe;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.AirAndFuel;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What keeps the truck's engine cool: as big as is listed for such a truck; the fan all but within the radiator's core
 * and clear of its shroud, and of whatever is behind it; the water and the air each going all the way round.
 */
class TruckCoolerTest {

    private static final double INCH = 2.54;
    private final DrivenTruck truck = new DrivenTruck();
    private final TruckCooler cooler = truck.cooling();
    private final Map<PartAt, Vec3> placed = truck.assembled().placed();

    @Test
    void asBigAsListedForSuchATruck() {
        final Radiator radiator = cooler.support().radiator();
        assertEquals(35.75, 2 * radiator.size().half() / INCH, 0.01);
        assertEquals(38.625, radiator.size().high() / INCH, 0.01);
        assertEquals(34.5, cooler.air().cooler().size().high() / INCH, 0.01);
        assertEquals(33, 2 * cooler.shroud().ring() / INCH, 0.01);
        assertEquals(4, 2 * cooler.air().hot().out() / INCH, 0.01);
        assertEquals(2.5, 2 * cooler.water().upper().bore() / INCH, 0.01);
    }

    @Test
    void theFanWithinTheCoreAndClearOfTheShroudAndOfWhatIsBehindIt() {
        final Vec3 middle = cooler.fan().middle();
        final PartAt fan = one(new ServiceParts.CoolingFan());
        final double reach = fan.shape().form().points().stream().map(p -> p.plus(placed.get(fan)))
                .mapToDouble(p -> Math.hypot(p.x() - middle.x(), p.y() - middle.y())).max().orElseThrow();
        assertEquals(16 * INCH, reach, 0.3);
        assertTrue(cooler.shroud().ring() - reach > 1, "clear by " + (cooler.shroud().ring() - reach));
        final Radiator radiator = cooler.support().radiator();
        assertTrue(radiator.middle().y() - radiator.size().half() < middle.y() - reach, "no lower than the core");
        final double over = Math.acos((radiator.middle().y() + radiator.size().half() - middle.y()) / reach);
        assertTrue((over - Math.sin(over) * Math.cos(over)) / Math.PI < 0.1, "less than a tenth of it over the core");
        assertTrue(cooler.shroud().ring() < radiator.size().high() / 2, "nor wider");
    }

    /** From the engine to the radiator on top and back from under it; from the turbocharger round to the manifold. */
    @Test
    void theWaterAndTheAirAllTheWayRound() {
        final Radiator radiator = cooler.support().radiator();
        assertTrue(cooler.water().upper().to().at().y() > radiator.middle().y() + radiator.size().half());
        assertTrue(cooler.water().lower().to().at().y() < radiator.middle().y() - radiator.size().half());
        assertTrue(cooler.water().upper().from().at().x() > 0 && cooler.water().lower().from().at().x() < 0,
                "from the thermostat on the right, to the pump on the left");
        final ChargePipe hot = cooler.air().hot();
        final ChargePipe cold = cooler.air().cold();
        assertEquals(0.8, hot.corners().getLast().minus(cooler.air().cooler().neck(1).at()).length(), 1e-9);
        assertEquals(0.8, cold.corners().getFirst().minus(cooler.air().cooler().neck(-1).at()).length(), 1e-9);
        assertEquals(0.8, cold.corners().getLast().minus(truck.engine().at(" inlet manifold", "in")).length(), 1e-9);
        assertEquals(4, count(new AirAndFuel.ConnectingHose()) - 1, "besides the burnt gas's");
        assertEquals(2 * 4 + 2 * 2, count(new AirAndFuel.HoseClamp()) - 2, "besides that one's");
    }

    @Test
    void aboutAsHeavyAsItShouldBeDry() {
        final Weighing weighing = new Weighing();
        double all = 0;
        for (final PartAt part : placed.keySet()) {
            if (part.part().group() == Group.COOLING) {
                all += weighing.kilograms(part.part());
            }
        }
        assertTrue(all > 40 && all < 90, "kg: " + all);
    }

    private PartAt one(final ServiceParts.CoolingFan kind) {
        final List<PartAt> found = placed.keySet().stream().filter(p -> p.part().is(kind)).toList();
        assertEquals(1, found.size());
        return found.getFirst();
    }

    private long count(final Leaf<?> kind) {
        return placed.keySet().stream().map(PartAt::part).filter((Part p) -> p.is(kind)).count();
    }
}
