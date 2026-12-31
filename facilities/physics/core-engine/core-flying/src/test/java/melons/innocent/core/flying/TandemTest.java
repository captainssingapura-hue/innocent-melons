package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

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
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Fin;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Hub;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Turbine;
import melons.innocent.core.vehicles.Weight;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A large helicopter with two large rotors, one behind the other, from standing to landing. */
class TandemTest {

    private static final int RATE = 120;
    private static final double WEIGHT = 15_000 * 9.81;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Feathered rotor(final Spot at, final double leans, final int way) {
        return new Feathered(new Fan(at, new Spot(0, Math.cos(leans), Math.sin(leans)), 9.144, 3, 2.44, -0.05, way,
                1_250, 13_500, 119_000), 0.38, 23.56);
    }

    private Sheet sheet() {
        final Turbine fed = new Turbine(2, 3_562_000, 5_593_000, 3_100);
        return new Sheet(new Weight(15_000, 2.2, 24_494, 2, List.of(new Lump("engines", 1_000, new Spot(0, 3, -5.4)),
                new Lump("fuel", 2_000, new Spot(0, 1, -0.3)))), new Carried.ByTandem(rotor(new Spot(0, 4.35, 5.925),
                        0.157, -1), rotor(new Spot(0, 5.5, -5.925), 0.07, 1), new Hub(0.28, 120_000, 0.08, 0.3),
                        List.of(new Fin(new Spot(0, 4.1, -5.9), new Spot(1, 0, 0), 5)), new Flown(83.9, 18, 20, 7.7, 5,
                                0.5, Math.toRadians(18), Math.toRadians(35)), fed), Optional.of(new Power(fed.limit(),
                                        0, 4.4, 0)), List.of(new Block(Block.Sort.BODY, "cabin", 2.6, 0.5, 2.95, -7,
                                                7.9), new Block(Block.Sort.UNDER, "front wheels", 3.4, 0, 0.6, 2.7,
                                                        3.3), new Block(Block.Sort.UNDER, "back wheels", 3.4, 0, 0.6,
                                                                -4.2, -3.6)));
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 20, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight set() {
        final Flight set = new Flight(new FromSheet(sheet()).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new
                Spot(0, 0, 0)));
        return set.fed(new Turbines(((Carried.ByTandem) sheet().carried()).fed()));
    }

    private Flight told(final Flight from, final Asked asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = engine.simulated(now.in(round(now.moves().at())), new Tick(ticks++, RATE), List.of(asked)).state();
        }
        return now;
    }

    /** Up in the air and standing still there. */
    private Flight up() {
        return told(told(set(), UP, 8), NOTHING, 14);
    }

    private double head(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    private double nose(final Flight now) {
        return Math.toDegrees(Math.asin(now.ahead().up()));
    }

    /** Neither rotor's push has to be held against: it stands level from side to side, its nose a little up. */
    @Test
    void itTakesOffAndLetGoStaysOverItsSpot() {
        final Flight up = up();
        final Flight later = told(up, NOTHING, 10);
        assertTrue(up.nought().up() > 40, () -> "up at " + up.nought());
        assertEquals(0, later.nought().minus(up.nought()).length(), 1);
        assertEquals(WEIGHT, later.spins().getFirst().lifts() + later.spins().getLast().lifts(), 0.03 * WEIGHT);
        assertEquals(0, later.moves().turned().turned(new Spot(1, 0, 0)).up(), 0.01);
        assertEquals(6.5, nose(later), 1.5);
        assertTrue(later.watts() > 2.2e6 && later.watts() < 3.4e6, () -> "it takes " + later.watts());
    }

    @Test
    void setDownItStandsWithItsRotorsTurning() {
        Flight now = told(up(), DOWN, 6);
        double fast = 0;
        while (!now.stands() && ticks < 90 * RATE) {
            now = told(now, DOWN, 1.0 / RATE);
            fast = Math.max(0, -now.moves().goes().up());
        }
        final double touched = fast;
        assertTrue(touched < 1, () -> "it came down with " + touched);
        final Flight down = told(now, NOTHING, 5);
        assertEquals(0, down.nought().up(), 0.03);
        assertEquals(1, down.over().up(), 1e-3);
        assertEquals(0, down.moves().goes().length(), 0.01);
        assertEquals(225, down.rpm(), 2);
    }

    /** Fast ahead its shafts lean as far as it has to, and what carries people in it is level. */
    @Test
    void fastItGoesLevel() {
        final Flight up = up();
        final Flight fast = told(up, AHEAD, 45);
        assertEquals(83.9, fast.moves().goes().along(), 1.5);
        assertEquals(up.nought().up(), fast.nought().up(), 2);
        assertEquals(0, nose(fast), 4);
        assertTrue(fast.watts() < 5.3e6, () -> "it takes " + fast.watts());
    }

    /** The one behind works in what the one ahead blows down; going aside, neither does, and it takes less. */
    @Test
    void asideItTakesLessThanAheadAsFast() {
        final Flight up = up();
        final Flight ahead = told(up, new Asked(0.2, 0, 0, 0), 20);
        final Flight aside = told(up, new Asked(0, 1, 0, 0), 20);
        assertEquals(ahead.moves().goes().length(), aside.moves().goes().length(), 5);
        assertTrue(aside.watts() < 0.95 * ahead.watts(), () -> aside.watts() + " aside, " + ahead.watts() + " ahead");
    }

    @Test
    void letGoAtSpeedItStopsAsHighAsItWas() {
        final Flight fast = told(up(), AHEAD, 40);
        assertTrue(fast.moves().goes().along() > 78);
        Flight stopped = fast;
        for (int k = 0; k < 100; k++) {
            stopped = told(stopped, NOTHING, 0.5);
            final Flight now = stopped;
            assertTrue(now.rpm() < 245, () -> "its rotors turn at " + now.rpm());
            assertEquals(fast.nought().up(), now.nought().up(), 3);
        }
        assertEquals(0, stopped.moves().goes().length(), 0.6);
        assertEquals(head(fast), head(stopped), 3);
    }

    @Test
    void itTurnsAboutAndKeepsPointingWhereItIsLetGo() {
        final Flight up = up();
        final Flight round = told(told(up, new Asked(0, 0, 0, 1), 4), NOTHING, 8);
        assertTrue(head(round) > 60 && head(round) < 150, () -> "it points to " + head(round));
        assertEquals(head(round), head(told(round, NOTHING, 5)), 1);
        assertEquals(0, round.nought().minus(up.nought()).length(), 3);
    }

    @Test
    void withNoEngineItsRotorsWindmill() {
        final Flight on = told(told(up(), UP, 30), new Asked(0.45, 0, 0, 0), 20);
        final Flight off = told(on.fed(on.supply().switched(new Switched(false))), new Asked(0.45, 0, 0, 0), 12);
        assertEquals(0, off.watts(), 1_000);
        assertTrue(off.rpm() > 200, () -> "its rotors turn at " + off.rpm());
        final double sinks = -off.moves().goes().up();
        assertTrue(sinks > 6 && sinks < 15, () -> "it sinks with " + sinks);
        assertTrue(off.over().up() > 0.9);
    }

    /** The one behind beats the air the one ahead has been through, even standing. */
    @Test
    void itsBladesAreAlwaysHeardCrossing() {
        final Flight up = up();
        assertTrue(up.slaps(1) > 0.3 && up.slaps(0) < 0.1, () -> up.slaps(0) + ", " + up.slaps(1));
        assertEquals(0, set().slaps(1), 1e-9);
    }
}
