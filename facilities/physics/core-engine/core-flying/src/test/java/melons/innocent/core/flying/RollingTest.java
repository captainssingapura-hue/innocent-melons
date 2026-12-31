package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A helicopter on its wheels, two ahead with brakes and one that trails, going along the ground. */
class RollingTest {

    private static final int RATE = 120;
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Flight set() {
        final Sheet of = new MainAndTailTest().sheet();
        final Carried.ByMainAndTail by = (Carried.ByMainAndTail) of.carried();
        final Sheet wheeled = new Sheet(of.weight(), new Carried.ByMainAndTail(by.main(), by.hub(), by.tail(), by
                .fins(), by.flown(), by.fed(), List.of(new Leg(new Spot(-1.35, 0.33, 1.2), 0.33, 0.12, 0.3, false,
                        true), new Leg(new Spot(1.35, 0.33, 1.2), 0.33, 0.12, 0.3, false, true), new Leg(new Spot(0,
                                0.21, -7.6), 0.21, 0.08, 0.2, true, false))), of.power(), of.blocks());
        return told(new Flight(new FromSheet(wheeled).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new Spot(0,
                0, 0))).fed(new Turbines(by.fed())), NOTHING, 3);
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 14, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight told(final Flight from, final Asked asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = engine.simulated(now.in(round(now.moves().at())), new Tick(ticks++, RATE), List.of(asked)).state();
        }
        return now;
    }

    private double heads(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    @Test
    void toldAheadItRollsStraightOnAndLetGoItIsBrakedAndStands() {
        final Flight stands = set();
        assertTrue(stands.stands());
        final Flight rolls = told(stands, AHEAD, 10);
        assertTrue(rolls.moves().goes().along() > 5 && rolls.moves().goes().along() < 9, () -> "it goes " +
                rolls.moves() .goes());
        assertEquals(0, rolls.nought().across(), 0.5);
        assertEquals(0, rolls.nought().up(), 0.15);
        assertTrue(rolls.rolls().getFirst().turns() > 5 / 0.33, "its wheels turn");
        final Flight later = told(rolls, NOTHING, 6);
        assertTrue(later.stands());
        assertEquals(0, later.moves().goes().length(), 0.02);
        assertEquals(later.nought().along(), told(later, NOTHING, 5).nought().along(), 0.02);
    }

    @Test
    void itTurnsAboutWhereItStandsItsTailWheelComingRound() {
        final Flight now = told(set(), new Asked(0, 0, 0, 1), 3);
        assertTrue(heads(now) > 45, () -> "it points " + heads(now));
        assertTrue(now.nought().length() < 4, () -> "it is at " + now.nought());
        assertTrue(Math.abs(now.rolls().getLast().steered()) > 1, () -> "that points " + now.rolls().getLast());
        assertEquals(0, now.rolls().getFirst().steered());
    }

    @Test
    void rollingFastItGoesRoundABendAndDoesNotTipOver() {
        final Flight now = told(told(set(), AHEAD, 12), new Asked(1, 0, 0, 1), 6);
        assertTrue(heads(now) > 40 && heads(now) < 120, () -> "it points " + heads(now));
        assertTrue(now.over().up() > 0.99, () -> "it leans " + now.over());
    }

    @Test
    void toldUpItLeavesTheGroundAndComesBackToStandOnItsWheels() {
        Flight now = told(told(set(), new Asked(0, 0, 1, 0), 4), NOTHING, 4);
        assertTrue(now.nought().up() > 5);
        now = told(now, new Asked(0, 0, -1, 0), 20);
        assertTrue(now.stands());
        assertEquals(0, now.nought().up(), 0.03);
    }
}
