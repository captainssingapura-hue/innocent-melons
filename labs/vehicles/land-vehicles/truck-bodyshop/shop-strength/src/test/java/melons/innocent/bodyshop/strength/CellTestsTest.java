package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Material;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A day cab's safety cell tested as a heavy truck's cab is, its bars alone, as strong by its joints as aluminium is by
 * a weld.
 */
@Tag("slow")
class CellTestsTest {

    /** What of its strength heat-treated aluminium keeps beside a weld, about. */
    private static final double WELDED = 0.6;
    /** From the roof rail's inside to the head of whoever sits there, about, in centimetres. */
    private static final double ROOM = 29;
    /** What the front axle may carry, in newtons. */
    private static final double AXLE = 5_670 * 9.81;
    private final CellTests tests = new CellTests(new SafetyCell(), Material.ALUMINIUM, WELDED);

    @Test
    void nothingGivesUnderAsMuchAsTheFrontAxleMayCarry() {
        assertTrue(tests.roof().first() > AXLE, "gives first at " + tests.roof().first());
        assertTrue(tests.roof().newtons(2) > CellTests.MOST, "the most any cab is pressed with, within 2 cm");
    }

    @Test
    void struckFromTheSideItStopsShortOfAHead() {
        final double moved = tests.side().moved(CellTests.SIDE);
        assertTrue(moved < ROOM, "moved " + moved);
    }

    @Test
    void struckOnThePillarsItStopsAheadOfTheSteeringWheel() {
        final double moved = tests.pillars().moved(CellTests.PILLARS);
        assertTrue(moved < 40, "moved " + moved);
    }

    /** One with a box behind it, open to that, without the bow over its lock posts. */
    @Test
    void aSleepersStrongEnoughToo() {
        final CellTests sleeper = new CellTests(new SafetyCell(CabKind.SLEEPER), Material.ALUMINIUM, WELDED);
        assertTrue(sleeper.roof().first() > AXLE, "gives first at " + sleeper.roof().first());
        assertTrue(sleeper.roof().newtons(2) > CellTests.MOST, "pressed");
        assertTrue(sleeper.side().moved(CellTests.SIDE) < ROOM, "moved " + sleeper.side().moved(CellTests.SIDE));
        assertTrue(sleeper.pillars().moved(CellTests.PILLARS) < 40, "struck on the pillars");
    }

    @Test
    void thickerWallsMoveLess() {
        final SafetyCell cell = new SafetyCell();
        final CellTests thick = new CellTests(cell.thickened(new CabParts.EngineHoop(), 1.0), Material.ALUMINIUM,
                WELDED);
        assertTrue(thick.side().moved(CellTests.SIDE) < tests.side().moved(CellTests.SIDE));
        assertEquals(0, tests.side().steps().getFirst().newtons());
    }
}
