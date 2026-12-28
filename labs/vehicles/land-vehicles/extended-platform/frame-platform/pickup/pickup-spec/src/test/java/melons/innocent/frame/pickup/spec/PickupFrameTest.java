package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The light pickup's frame as said: as wide as the published drawings have it at the front, under the cab and at the
 * rear axle; as deep; its middle piece straight and level all the way; and a longer wheelbase a longer middle piece and
 * nothing else; and each kind of part as thick as it is said to be.
 */
class PickupFrameTest {

    private final PickupFrame frame = new PickupFrame();

    @Test
    void asWideAndAsDeepAsTheDrawingsHaveIt() {
        assertEquals(95.8, 2 * frame.across().at(65).far(), 0.05, "across at the front");
        assertEquals(121.2, 2 * frame.across().at(-170).far(), 0.05, "across under the cab");
        assertEquals(97.2, 2 * frame.across().at(-369.4).far(), 0.05, "across at the rear axle, as published");
        assertEquals(7.2, frame.across().at(-369.4).wide(), 0.05, "a rail's width there, as published");
        assertEquals(20.2, frame.upright().at(-170).wide(), 0.05, "a rail's depth under the cab");
        assertEquals(35, frame.upright().at(-170).near(), 1e-9, "its bottom over the ground");
    }

    @Test
    void theMiddlePieceStraightAndLevelAllTheWay() {
        final MiddlePiece middle = frame.middle();
        assertTrue(frame.across().straight(middle.from(), middle.to()));
        assertTrue(frame.upright().straight(middle.from(), middle.to()));
        assertFalse(frame.across().straight(middle.from() + 5, middle.to()), "no longer than it can be, ahead");
        assertFalse(frame.upright().straight(middle.from(), middle.to() - 5), "nor behind");
        assertEquals(97.4, middle.length(), 1e-9);
    }

    @Test
    void aLongerWheelbaseALongerMiddlePieceAndNothingElse() {
        final PickupFrame longer = new PickupFrame(399.6, frame.ground(), frame.pressed(), frame.thick());
        assertEquals(frame.middle().length() + 30.2, longer.middle().length(), 1e-9);
        assertEquals(frame.middle().from(), longer.middle().from(), 1e-9);
        assertEquals(frame.across().at(-369.4 + 60).far(), longer.across().at(-399.6 + 60).far(), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> new PickupFrame(285, 35, frame.pressed(),
                frame.thick()).middle(),
                "too short for these two ends");
    }

    @Test
    void eachKindOfPartAsThickAsItIsSaidAndNoOtherChanged() {
        final PickupFrame thinner = frame.thickened(new FrameParts.MiddleRail(), 0.35);
        assertEquals(0.35, thinner.thick().of(new FrameParts.MiddleRail()));
        assertEquals(0.5, thinner.thick().of(new FrameParts.FrontRail()));
        assertEquals(0.5, frame.thick().of(new FrameParts.MiddleRail()), "the one it was made from as it was");
        assertEquals(frame.across(), thinner.across(), "as wide outside");
        assertThrows(IllegalArgumentException.class, () -> frame.thickened(new FrameParts.MiddleRail(), 0));
        assertThrows(IllegalArgumentException.class, () -> frame.thickened(new FrameParts.MiddleRail(), 3));
    }
}
