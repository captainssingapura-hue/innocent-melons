package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The heavy pickup's frame by its figures: as wide, as high and as long as published; straight in the middle; longer
 * there alone with the wheelbase; and refusing what is not made for it yet.
 */
class HeavyFrameFiguresTest {

    private final PickupFrame frame = new PickupFrame(FrameSize.HEAVY);
    private final double rear = -frame.wheelbase();

    @Test
    void asWideAndAsDeepAsPublished() {
        assertEquals(95.8, 2 * frame.across().at(rear).far(), 0.05, "across at the rear axle");
        assertEquals(6.1, frame.across().at(rear).wide(), 0.05, "a rail's width there");
        assertEquals(105.5, rear - frame.rear().free(), 1e-9, "from the rear axle to its end");
        assertEquals(61.4, frame.upright().at(0).near(), 3, "over the ground at the front axle, empty");
        assertEquals(69.9, frame.upright().at(rear).near(), 3, "and at the rear one");
        assertEquals(12.5, frame.upright().at(rear + 100).far() - frame.upright().at(-200).far(), 0.5,
                "the step up behind the cab");
        assertTrue(frame.upright().at(-200).wide() > new PickupFrame().upright().at(-170).wide(),
                "deeper than the light one's");
    }

    @Test
    void theMiddlePieceStraightAndLevelAllTheWay() {
        final MiddlePiece middle = frame.middle();
        assertTrue(frame.across().straight(middle.from(), middle.to()));
        assertTrue(frame.upright().straight(middle.from(), middle.to()));
        assertFalse(frame.across().straight(middle.from() + 5, middle.to()), "no longer than it can be, ahead");
    }

    /** The longer of the two published for four doors: all the more of it straight, the cab's where they were. */
    @Test
    void aLongerWheelbaseALongerMiddlePieceAndNothingElse() {
        final PickupFrame longer = new PickupFrame(447, frame.ground(), frame.pressed(), frame.thick(), frame.kind(),
                frame.size());
        assertEquals(frame.middle().length() + 41.1, longer.middle().length(), 1e-9);
        assertEquals(frame.middle().crossmembers(), longer.middle().crossmembers());
        assertEquals(frame.across().at(rear + 60).far(), longer.across().at(-447 + 60).far(), 1e-9);
        assertEquals(frame.crossmembers().size(), longer.crossmembers().size());
    }

    @Test
    void refusingWhatIsNotMadeForItYet() {
        assertThrows(IllegalArgumentException.class, () -> frame.on(RearKind.INDEPENDENT).rearSuspension());
        assertTrue(frame.underslung().tank().isEmpty() && frame.underslung().hangers().size() == 2);
        assertTrue(frame.differentialEyes().isEmpty() && frame.antiRollBar().isEmpty());
        assertFalse(frame.suspension().wishbones());
        assertEquals(FrameSize.HEAVY, frame.thickened(new FrameParts.MiddleRail(), 0.7).size());
    }
}
