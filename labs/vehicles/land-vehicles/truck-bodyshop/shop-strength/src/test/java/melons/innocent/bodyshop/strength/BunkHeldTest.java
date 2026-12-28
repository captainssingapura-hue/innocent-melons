package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.BunkLines;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Material;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A sleeper thrown ahead as hard as the law asks: its bed's straps hold, and the cab's bars that those end on. */
@Tag("slow")
class BunkHeldTest {

    /** What webbing for a belt across the lap alone has to bear, in newtons. */
    private static final double WEBBING = 26_689;
    private static final double WELDED = 0.6;
    private final SafetyCell cell = new SafetyCell(CabKind.SLEEPER);
    private final BunkHeld held = new BunkHeld(cell, new BunkLines(cell), Material.ALUMINIUM, WELDED);

    @Test
    void theStrapsAreNotPulledAsHardAsABeltMustBear() {
        assertTrue(held.pull() > BunkHeld.PUSH / 2, "more than its share of the push: " + held.pull());
        assertTrue(held.pull() < WEBBING / 1.5, "pulled " + held.pull());
        assertTrue(held.thrown() < 70, "thrown " + held.thrown());
    }

    @Test
    void noBarOfTheCabGives() {
        assertTrue(held.roof() > 2, "the roof's bow: " + held.roof());
        assertTrue(held.floor() > 2, "the floor: " + held.floor());
    }

    @Test
    void whatPullsBackIsAsMuchAsThePush() {
        final double low = Math.atan2(held.thrown(), 101 - 14.4 - 4);
        final double high = Math.atan2(held.thrown(), 250 - 101);
        assertEquals(BunkHeld.PUSH / 2, held.pull() * (Math.sin(low) + Math.sin(high)), BunkHeld.PUSH / 50);
    }
}
