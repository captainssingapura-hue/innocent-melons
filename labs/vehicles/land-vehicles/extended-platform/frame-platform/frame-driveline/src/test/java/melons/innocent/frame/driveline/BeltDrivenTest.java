package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.belts.BeltLayout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the engine's belt turns and what cools it: the belt far enough round each pulley to turn it, and clear of
 * itself; the radiator as big as a light pickup's; and its hoses from neck to neck, as wide as they should be all
 * along.
 */
class BeltDrivenTest {

    private final EngineInFrame engine = new EngineInFrame(new PickupFrame());
    private final BeltLayout layout = new PickupBelts().light();
    private final Cooling cooling = new Cooling(new BeltDriven(engine));

    @Test
    void itsBeltFarEnoughRoundWhatItTurns() {
        final List<BeltLayout.Turned> all = layout.all();
        final double crank = Math.toDegrees(layout.line().wrapped(all.indexOf(layout.crank())));
        assertTrue(crank > 160, "the crank, which pulls: " + crank);
        for (final BeltLayout.Turned turned : List.of(layout.alternator(), layout.pump(), layout.compressor())) {
            final double wrapped = Math.toDegrees(layout.line().wrapped(all.indexOf(turned)));
            assertTrue(wrapped > 85, turned + ": " + wrapped);
        }
    }

    /** From a metre and three quarters to a little over two metres is what is sold for one such belt. */
    @Test
    void itsBeltAsLongAsOneMayBeBought() {
        final double length = layout.line().length();
        assertTrue(length > 165 && length < 230, "cm: " + length);
    }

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
    void eachAboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        final Accessories held = new Accessories(engine.ahead(), layout);
        assertEquals(5, weighing.kilograms(held.alternator()), 2);
        assertEquals(5, weighing.kilograms(held.compressor()), 2);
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
