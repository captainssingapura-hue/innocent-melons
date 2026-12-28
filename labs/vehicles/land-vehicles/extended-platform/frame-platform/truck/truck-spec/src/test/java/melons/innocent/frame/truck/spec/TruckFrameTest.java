package melons.innocent.frame.truck.spec;

import melons.innocent.frame.existences.FrameParts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A truck's frame as figures: as wide, as high and as long as is published, its crossmembers where they are drawn, and
 * at any wheelbase none too far from the next.
 */
class TruckFrameTest {

    /** Where a cab without a bed ends: 126 in behind the bumper. */
    private static final double CAB = 118.5 - 126 * 2.54;
    private final TruckFrame frame = new TruckFrame();

    @Test
    void asWideAsHighAndAsLongAsIsPublished() {
        assertEquals(90, 2 * frame.across().at(0).far(), 1e-9, "by the engine");
        assertEquals(85.6, 2 * frame.across().at(-400).far(), 1e-9, "behind the cab");
        assertEquals(83.4, 2 * frame.inside(-400), 1e-9, "from web to web");
        assertEquals(102.5, frame.ground() + frame.rail().high(), 1e-9, "its top over the ground, laden");
        assertEquals(861.6, 131.5 - frame.back(), 0.01, "from the bumper to its end");
    }

    @Test
    void itsRailsComeInFromSixteenToTwentyHundredBehindTheFrontAxle() {
        assertTrue(frame.across().straight(frame.front(), -160));
        assertTrue(frame.across().straight(-200, frame.back()));
        assertEquals(43.9, frame.across().at(-180).far(), 0.01, "half way in, half way back");
    }

    @Test
    void itsCrossmembersByTheAxlesAsFarAheadOfThemAsAreDrawn() {
        assertEquals(List.of(-320.0, -462.65, -592.15), frame.crossmembers().stream()
                .map(GussetedCrossmember::along).map(a -> Math.round(a * 1000) / 1000.0).toList());
        assertEquals("first axle crossmember", frame.root().name());
    }

    /** The day cab's, the two shorter sleepers', the longest there is; and two axles, the wheelbase of a European. */
    @ParameterizedTest
    @CsvSource({"442.5,129.5,2", "492.5,129.5,2", "542.5,129.5,3", "717.5,129.5,4", "370,0,1", "600,0,3"})
    void atAnyWheelbaseNoneOfThemTooFarFromTheNextNorTooNear(final double wheelbase, final double spread,
                                                            final int many) {
        final List<GussetedCrossmember> all = new TruckFrame(wheelbase, spread).crossmembers();
        assertEquals(many, all.size());
        for (int k = 1; k < all.size(); k++) {
            final double gap = all.get(k - 1).along() - all.get(k).along();
            assertTrue(gap >= 60 && gap <= 150, all.get(k).name() + ": " + gap);
        }
        assertEquals(many, all.stream().map(GussetedCrossmember::name).distinct().count(), "each its own name");
    }

    /** A rigid truck's: the wheelbase it is offered with, room for a body 24 ft long, and no coupling. */
    @Test
    void aRigidOneAsLongAsABodyWants() {
        final TruckFrame rigid = new TruckFrame(TruckKind.RIGID);
        assertEquals(270 * 2.54, rigid.wheelbase(), 1e-9);
        assertEquals(24 * 30.48, CAB - rigid.back(), 30, "from the cab to its end");
        assertEquals(List.of(), rigid.coupling().stream().toList());
        assertTrue(frame.coupling().isPresent());
        final List<GussetedCrossmember> all = rigid.crossmembers();
        assertEquals("overhang crossmember 1", all.getLast().name());
        for (int k = 1; k <= all.size(); k++) {
            final double next = k < all.size() ? all.get(k).along() : rigid.back();
            assertTrue(all.get(k - 1).along() - next <= 150, all.get(k - 1).name());
        }
    }

    @Test
    void eachPartAsThickAsItIsSaid() {
        assertEquals(1.1, frame.thick().of(new FrameParts.ChannelRail()));
        final TruckFrame lighter = frame.thickened(new FrameParts.ChannelRail(), 0.8);
        assertEquals(85.6, 2 * lighter.across().at(-400).far(), 1e-9, "no narrower outside");
        assertEquals(84, 2 * lighter.inside(-400), 1e-9);
        assertEquals(frame.thick().of(new FrameParts.EndCrossmember()),
                lighter.thick().of(new FrameParts.EndCrossmember()));
    }

    @Test
    void refusesAxlesTooNearTheFrontOne() {
        assertThrows(IllegalArgumentException.class, () -> new TruckFrame(300, 0));
        assertThrows(IllegalArgumentException.class, () -> new TruckFrame(500, -1));
        assertThrows(IllegalArgumentException.class, () -> new TruckTail(50, false));
    }
}
