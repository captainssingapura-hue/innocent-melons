package melons.innocent.powertrain.petrol.front;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What two belts turn on an engine's front, wherever that is: the belts as they are sold for it, far enough round all
 * they turn and clear of what they only pass.
 */
class TwoBeltsTest {

    private static final double INCH = 2.54;

    private final TwoBelts belts = new TwoBelts(new Carrying(new Mat4(new Vec3(0, 95, -8))), "V8");

    @Test
    void itsBeltInTheOrderAndOfTheLengthItsEngineIsSoldWith() {
        assertEquals(List.of(BeltLayout.What.CRANK, BeltLayout.What.TENSIONER, BeltLayout.What.PUMP,
                BeltLayout.What.UPPER_IDLER, BeltLayout.What.ALTERNATOR, BeltLayout.What.IDLER,
                BeltLayout.What.STEERING), belts.main().all().stream().map(BeltLayout.Turned::what).toList());
        assertEquals(80.20, belts.main().line().length() / INCH, 0.1);
    }

    @Test
    void eachBeltFarEnoughRoundWhatItTurns() {
        assertTrue(wrapped(belts.main(), BeltLayout.What.CRANK) > 120);
        for (final BeltLayout.What what : List.of(BeltLayout.What.ALTERNATOR, BeltLayout.What.PUMP,
                BeltLayout.What.STEERING)) {
            assertTrue(wrapped(belts.main(), what) > 160, what + ": " + wrapped(belts.main(), what));
        }
        assertTrue(wrapped(belts.climate(), BeltLayout.What.CRANK) > 170);
        assertTrue(wrapped(belts.climate(), BeltLayout.What.COMPRESSOR) > 170);
    }

    private double wrapped(final BeltLayout layout, final BeltLayout.What what) {
        return Math.toDegrees(layout.line().wrapped(layout.all().indexOf(layout.of(what))));
    }

    /** Pulleys on one belt are a centimetre and a half apart, or more. */
    @Test
    void itsPulleysClearOfEachOther() {
        for (final BeltLayout layout : List.of(belts.main(), belts.climate())) {
            for (final BeltLayout.Turned one : layout.all()) {
                layout.all().stream().filter(t -> t != one).forEach(other -> assertTrue(
                        apart(one.at(), other.at()) > one.round() + other.round() + 1.5, one + " " + other));
            }
        }
    }

    private double apart(final Spot a, final Spot b) {
        return Math.hypot(a.u() - b.u(), a.v() - b.v());
    }

    @Test
    void whatItTurnsAboutAsHeavyAsItShouldBe() {
        final Weighing weighing = new Weighing();
        assertEquals(5, weighing.kilograms(belts.held().alternator()), 2);
        assertEquals(5, weighing.kilograms(belts.held().compressor()), 2);
    }
}
