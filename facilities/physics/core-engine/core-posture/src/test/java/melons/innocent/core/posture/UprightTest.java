package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * A humanoid's sizes and postures, as values. Its sizes are scaled alike every way, and a turn of its gait is
 * longer the nearer a run it goes. Two postures of one kind are told apart by a share, every number of the one
 * going evenly to the other's; of two kinds it is the one until half way and the other after. A leg's other is
 * the other.
 */
class UprightTest {

    private final Spot nowhere = new Spot(0, 0, 0);
    private final Spot up = new Spot(0, 1, 0);

    @Test
    void itsSizesAreScaledAlikeEveryWayAndATurnOfItsGaitIsLongerTheNearerARunItGoes() {
        final Biped man = new Biped();
        assertEquals(188, man.tall(), 0);
        final Biped smaller = man.scaled(0.5);
        assertEquals(new Biped(94, 32, 47.5, 9.5, 13, 75, 130, 80), smaller);
        assertEquals(150, man.stride(0), 0, "at a stroll");
        assertEquals(205, man.stride(0.5), 0);
        assertEquals(260, man.stride(1), 0, "at a run");
        assertEquals(260, man.stride(3), 0, "and no longer however fast");
    }

    @Test
    void twoPosturesOfOneKindAreToldApartByAShare() {
        final OnFeet level = new OnFeet(new Foot(1, 0, -9.5, 0, 0, up), new Foot(1, 0, 9.5, 0, 0, up), nowhere, 2,
                0, 0, Leg.LEFT);
        final OnFeet aslant = new OnFeet(new Foot(1, 0, -9.5, -4, 0, up), new Foot(0, 0, 9.5, 6, 0, up),
                new Spot(0, 0, 300), 3, 0.5, 1, Leg.LEFT);
        final OnFeet between = (OnFeet) level.toward(aslant, 0.25);
        assertEquals(-1, between.left().rise(), 1e-12);
        assertEquals(1.5, between.right().rise(), 1e-12);
        assertEquals(0.75, between.right().bears(), 1e-12);
        assertEquals(75, between.going().along(), 1e-12);
        assertEquals(2.25, between.strode(), 1e-12);
        assertEquals(0.25, between.crouch(), 1e-12);
        assertEquals(level, level.toward(aslant, 0));
        assertEquals(aslant, level.toward(aslant, 1));
    }

    @Test
    void ofTwoKindsItIsTheOneUntilHalfWayAndTheOtherAfter() {
        final Upright afoot = new OnFeet(new Foot(-9.5), new Foot(9.5), nowhere, 0, 0, 0, Leg.LEFT);
        final Upright aloft = new InTheAir(new Spot(0, 200, 0), nowhere, 0, Leg.RIGHT);
        final Upright jetted = new OnJets(nowhere, 0.6, 0, Leg.RIGHT);
        assertSame(afoot, afoot.toward(aloft, 0.4));
        assertSame(aloft, afoot.toward(aloft, 0.6));
        assertSame(aloft, aloft.toward(jetted, 0.2));
        assertSame(jetted, aloft.toward(jetted, 0.9));
        assertEquals(0.8, ((OnJets) jetted.toward(new OnJets(nowhere, 1, 0, Leg.RIGHT), 0.5)).thrust(), 1e-12);
    }

    @Test
    void aLegsOtherIsTheOther() {
        assertEquals(Leg.RIGHT, Leg.LEFT.other());
        assertEquals(Leg.LEFT, Leg.RIGHT.other());
        assertEquals(Leg.LEFT, new InTheAir().leads(), "set down, its left leads");
    }
}
