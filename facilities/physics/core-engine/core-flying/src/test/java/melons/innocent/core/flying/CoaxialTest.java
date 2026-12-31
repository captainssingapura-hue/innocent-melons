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

/** A helicopter on two large rotors, one over the other, from standing to landing. */
class CoaxialTest {

    private static final int RATE = 120;
    private static final double WEIGHT = 9_800 * 9.81;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);
    private static final Asked ASIDE = new Asked(0, 1, 0, 0);
    private static final Asked ROUND = new Asked(0, 0, 0, 1);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Feathered rotor(final double high, final int way) {
        return new Feathered(new Fan(new Spot(0, high, 0), new Spot(0, 1, 0), 7.25, 3, 1.59, -0.05, way, 450, 4_000,
                56_000), 0.38, 31.4);
    }

    private Sheet sheet() {
        final Turbine fed = new Turbine(2, 1_765_000, 3_100_000, 1_487);
        return new Sheet(new Weight(9_800, 1.9, 10_800, 1.7, List.of(new Lump("engines", 900, new Spot(0, 2.4, -0.4)),
                new Lump("tail", 250, new Spot(0, 2.1, -6)))), new Carried.ByCoaxial(rotor(4.7, 1), rotor(3.4, -1),
                        new Hub(0.22, 70_000, 0.07, 0.3), List.of(new Fin(new Spot(0, 2.3, -8), new Spot(1, 0, 0), 2.2),
                                new Fin(new Spot(0, 2.4, -6.5), new Spot(1, 0, 0), 2.2)), Math.toRadians(25),
                        new Flown(83.3, 25, 22, 12, 6, 1.2, Math.toRadians(22), Math.toRadians(45)), fed), Optional.of(
                                new Power(fed.limit(), 0, 2.9, 0)), List.of(new Block(Block.Sort.BODY, "hull", 1.5,
                                        0.7, 2.7, -3, 1), new Block(Block.Sort.CABIN, "cockpit", 2, 0.7, 2.7, 1, 4.7),
                                                new Block(Block.Sort.WING, "tail", 0.6, 1.1, 2.4, -8.7, -3), new
                                                        Block(Block.Sort.UNDER, "front wheels", 0.5, 0, 0.44, 3.4,
                                                                3.8), new Block(Block.Sort.UNDER, "back wheels", 2.9,
                                                                        0, 0.7, -1.7, -0.9)));
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 20, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight set() {
        final Flight set = new Flight(new FromSheet(sheet()).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new
                Spot(0, 0, 0)));
        return set.fed(new Turbines(((Carried.ByCoaxial) sheet().carried()).fed()));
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
        return told(told(set(), UP, 8), NOTHING, 10);
    }

    private double head(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    /** Nothing pushes it aside, so it stands upright; the lower rotor, in the upper's wash, is the dearer to turn. */
    @Test
    void itStandsUprightInTheAirPointingWhereItDid() {
        final Flight up = up();
        final Flight later = told(up, NOTHING, 10);
        assertTrue(up.nought().up() > 40, () -> "up at " + up.nought());
        assertEquals(0, later.nought().minus(up.nought()).length(), 1);
        assertEquals(1, later.over().up(), 0.002);
        assertEquals(0, head(later), 1);
        final double upper = later.spins().getFirst().lifts();
        final double lower = later.spins().getLast().lifts();
        assertEquals(WEIGHT, upper + lower, 0.03 * WEIGHT);
        assertTrue(upper > 1.05 * lower, () -> upper + " over " + lower);
        assertTrue(later.watts() > 1.3e6 && later.watts() < 2.1e6, () -> "it takes " + later.watts());
    }

    @Test
    void setDownItStandsWithItsRotorsTurning() {
        Flight now = told(up(), DOWN, 5);
        double fast = 0;
        while (!now.stands() && ticks < 90 * RATE) {
            now = told(now, DOWN, 1.0 / RATE);
            fast = Math.max(0, -now.moves().goes().up());
        }
        final double touched = fast;
        assertTrue(touched < 1, () -> "it came down with " + touched);
        final Flight down = told(now, NOTHING, 5);
        assertEquals(0, down.nought().up(), 0.03);
        assertEquals(0, down.moves().goes().length(), 0.01);
        assertEquals(300, down.rpm(), 3);
    }

    /** One lifts harder and the other as much less, so that it neither rises nor sinks for it, nor goes aside. */
    @Test
    void itTurnsAboutEitherWayWithoutRisingOrSinking() {
        final Flight up = up();
        for (final double way : new double[] {-1, 1}) {
            final Flight turning = told(up, new Asked(0, 0, 0, way), 2);
            assertTrue(way * head(turning) > 40, () -> "it points to " + head(turning));
            final Flight round = told(turning, NOTHING, 6);
            assertEquals(head(round), head(told(round, NOTHING, 5)), 1);
            assertEquals(0, round.nought().minus(up.nought()).length(), 1.5);
        }
    }

    @Test
    void fastItKeepsItsHeightAndGoesWhereItPoints() {
        final Flight up = up();
        final Flight fast = told(up, AHEAD, 45);
        assertEquals(83.3, fast.moves().goes().length(), 1.5);
        assertEquals(up.nought().up(), fast.nought().up(), 2);
        assertEquals(0, head(fast), 1);
        final Flight bends = told(fast, new Asked(1, 0, 0, 1), 5);
        assertTrue(head(bends) > 20, () -> "it points to " + head(bends));
        assertEquals(0, bends.moves().turned().turned(new Spot(1, 0, 0)).dot(bends.moves().goes().unit()), 0.17);
    }

    /** With no rotor at its tail it goes aside fast, its nose where it was. */
    @Test
    void itGoesAsideAndLetGoStopsAsHighAsItWas() {
        final Flight up = up();
        final Flight aside = told(up, ASIDE, 12);
        assertEquals(22, aside.moves().goes().across(), 1.5);
        assertEquals(0, head(aside), 4);
        Flight stopped = aside;
        for (int k = 0; k < 24; k++) {
            stopped = told(stopped, NOTHING, 0.5);
            assertEquals(up.nought().up(), stopped.nought().up(), 3);
        }
        assertEquals(0, stopped.moves().goes().length(), 0.6);
    }

    /** The air comes up through its rotors, where lifting harder no longer turns it as it did: its rudders do. */
    @Test
    void withNoEngineItComesDownTurningAsItIsTold() {
        final Flight on = told(told(up(), UP, 20), new Asked(0.45, 0, 0, 0), 20);
        final Flight off = told(on.fed(on.supply().switched(new Switched(false))), new Asked(0.45, 0, 0, 0), 10);
        assertEquals(0, off.watts(), 1_000);
        assertTrue(off.rpm() > 265, () -> "its rotors turn at " + off.rpm());
        final double sinks = -off.moves().goes().up();
        assertTrue(sinks > 6 && sinks < 16, () -> "it sinks with " + sinks);
        final Flight round = told(off, new Asked(0.45, 0, 0, 1), 3);
        assertTrue(head(round) > 10, () -> "it points to " + head(round));
        assertTrue(round.over().up() > 0.6);
    }

    /** Told a little of its lift is gone in its own wash, it is not all lost, a little more at every step. */
    @Test
    void comingDownIntoItsOwnWashItLosesSomeOfItsLiftAndNoMore() {
        Flight now = told(up(), UP, 20);
        for (int k = 0; k < 20; k++) {
            now = told(now, new Asked(-0.4, 0, -1, 0), 0.5);
            final double sinks = -now.moves().goes().up();
            assertTrue(sinks < 9, () -> "it sinks with " + sinks);
        }
    }
}
