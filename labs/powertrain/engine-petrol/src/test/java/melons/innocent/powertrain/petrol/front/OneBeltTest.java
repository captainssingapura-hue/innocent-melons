package melons.innocent.powertrain.petrol.front;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.powertrain.belts.BeltLayout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What one belt turns on an engine's front, wherever that is: the belt far enough round each pulley to turn it, and as
 * long as one is sold.
 */
class OneBeltTest {

    private final OneBelt belt = new OneBelt(new Carrying(new Mat4(new Vec3(3, 80, -12))), "V6");
    private final BeltLayout layout = belt.layout();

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
    void whatItTurnsAboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        final OneBeltAccessories held = new OneBeltAccessories(belt.ahead(), layout);
        assertEquals(5, weighing.kilograms(held.alternator()), 2);
        assertEquals(5, weighing.kilograms(held.compressor()), 2);
    }

    /** Each pulley of the belt once, by what the crank is called where it is. */
    @Test
    void allItsPulleysTurnWithTheCrank() {
        final List<Spinning> turning = belt.turning("the crank");
        assertEquals(layout.all().size(), turning.stream().map(Spinning::part).distinct().count());
        assertEquals(List.of("the crank"), turning.stream().map(Spinning::shaft).distinct().toList());
    }
}
