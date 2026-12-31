package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Map;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.PartAt;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.vehicles.mocks.Shape;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The airliner with two aisles, whose long wings bend. */
class WideAirlinerTest extends AirlinerFlights {

    WideAirlinerTest() {
        super("787");
    }

    @Test
    void itCruisesAsFastAndAsHighAsKnownOnAboutAsMuchFuel() {
        final Flight now = flown(going(251, HIGH), new Moved(), List.of(), 40);
        assertEquals(0.85, new Readings(now).mach(), 0.01);
        assertEquals(SEA, now.nought().up(), 8);
        assertEquals(5_600, ((Jets) now.supply()).burnt() * 3_600, 500);
    }

    /** As heavy as it may be, off within the 2,800 m that is published. */
    @Test
    void itFliesAWholeFlightByItselfAsHeavyAsItMayBe() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        assertEquals(2_600, new Readings(up).at().along(), 200);
        final Flight low = until(up, now -> phase() == Phase.FLARES, 900);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        stood(until(low, now -> phase() == Phase.STANDS, 90), 2_000);
    }

    /** It is long in getting higher then, and is not to slip off to one side before it is. */
    @Test
    void anEngineFailingAsItLiftsOffItKeepsStraightAndClimbsOnAndComesBack() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        failed = List.of(0);
        final double[] aside = {0};
        final Flight on = until(up, now -> {
            aside[0] = Math.max(aside[0], Math.abs(now.nought().across()));
            return phase() == Phase.GOES;
        }, 240);
        assertEquals(Phase.GOES, phase());
        assertTrue(aside[0] < 10, () -> "aside by " + aside[0]);
        assertTrue(new Readings(on).at().along() < 9_000, () -> "at " + on.nought());
        stood(until(on, now -> phase() == Phase.STANDS, 1_200), 2_400);
    }

    private void stood(final Flight now, final double within) {
        final Readings stood = new Readings(now);
        assertEquals(Phase.STANDS, phase());
        assertEquals(0, way(false).beside(stood.at()), 5);
        assertTrue(way(false).beyond(stood.at()) > 800 && way(false).beyond(stood.at()) < within, () -> "stopped at "
                + stood.at());
    }

    /** Standing it bears nothing; flying level, all of its weight: what is drawn of it follows. */
    @Test
    void itsWingTipsAreThreeMetresHigherAsItFliesThanAsItStands() {
        final Flight flies = flown(going(130, 0), new Moved(), List.of(), 10);
        assertEquals(0, up("right wing tip", ready(sheet)), 1);
        assertEquals(300, up("right wing tip", flies), 30);
        assertEquals(300, up("left wing tip", flies), 30);
        assertEquals(0, up("wing", flies), 1e-6);
        final double flap = up("right wing's roll 7", flies);
        assertTrue(flap > 100 && flap < up("right wing tip", flies), () -> "with the wing it is on: " + flap);
    }

    /** Each pair of a leg's wheels rolls about its own axle, and folds away with it, nearly as high as its hinge. */
    @Test
    void allFourWheelsOfALegAreFoldedAwayWithIt() {
        final Flight up = flown(going(130, 0), new Moved(), List.of(), 15);
        assertEquals(0, up.controls().legs());
        final Leg leg = up.craft().legs().getFirst().leg();
        final double hinge = 100 * (leg.folds().orElseThrow().hinge().up() - leg.at().up());
        assertEquals(hinge, up("left wheels", up), 25);
        assertEquals(hinge, up("left 2 wheels", up), 25);
    }

    /** How much higher the middle of a piece is drawn than where the mock has it, in centimetres. */
    private double up(final String called, final Flight now) {
        final Map<PartAt, Shape> shapes = craft.parts().shapes();
        final PartAt part = shapes.keySet().stream().filter(one -> shapes.get(one).name().equals(called)).findFirst()
                .orElseThrow();
        final Shape shape = shapes.get(part);
        final Vec3 at = shape.at().plus(shape.mesh().points().stream().reduce(new Vec3(0, 0, 0), Vec3::plus).times(1.0
                / shape.mesh().points().size()));
        final RoughShown shown = new RoughShown.Aired(now, now, craft.wings(), List.of(), 1).shown();
        final Mat4 to = craft.wheels().fanned(shown.fans()).apply(part);
        return to.at(1, 0) * at.x() + to.at(1, 1) * at.y() + to.at(1, 2) * at.z() + to.at(1, 3) - at.y();
    }
}
