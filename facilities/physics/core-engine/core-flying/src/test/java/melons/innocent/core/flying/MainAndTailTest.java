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

/** A heavy helicopter, a large rotor over it and a small one at its tail, from standing to landing. */
class MainAndTailTest {

    private static final int RATE = 120;
    private static final double WEIGHT = 7_300 * 9.81;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Sheet sheet() {
        final double leans = Math.toRadians(20);
        final Fan main = new Fan(new Spot(0, 3.76, 0.3), new Spot(0, Math.cos(0.05), Math.sin(0.05)), 8.18, 4, 2.12,
                -0.05, -1, 850, 9_500, 94_000);
        final Fan tail = new Fan(new Spot(0.7, 3.55, -9.6), new Spot(Math.cos(leans), Math.sin(leans), 0), 1.68, 4,
                0.98, 0, 1, 120, 30, 9_000);
        final Turbine fed = new Turbine(2, 1_418_000, 2_535_000, 1_090);
        return new Sheet(new Weight(7_300, 1.9, 9_979, 1.9, List.of(new Lump("engines", 1_100, new Spot(0, 2.7,
                -0.4)), new Lump("tail", 300, new Spot(0, 1.9, -6)), new Lump("fuel", 1_000, new Spot(0, 1, -1.9)))),
                new Carried.ByMainAndTail(new Feathered(main, 0.38, 27), new Hub(0.2, 215_000, 0.072, 0.3), new
                        Feathered(tail, 0.42, 124.6), List.of(new Fin(new Spot(0, 2.8, -9.2), new Spot(1, 0, 0), 3)),
                        new Flown(81.7, 15, 18, 8.4, 5, 0.6, Math.toRadians(20), Math.toRadians(38)), fed),
                                Optional.of(new Power(fed .limit(), 0, 3.3, 0)), List.of(
                                        new Block(Block.Sort.BODY, "cabin", 2.36, 0.42, 2.3, -2.6, 5.37),
                                        new Block(Block.Sort.UNDER, "left wheel", new Spot(-1.5, 0, 0.87), new Spot(
                                                -1.2, 0.66, 1.53)),
                                        new Block(Block.Sort.UNDER, "right wheel", new Spot(1.2, 0, 0.87), new Spot(
                                                1.5, 0.66, 1.53)),
                                        new Block(Block.Sort.UNDER, "tail wheel", 0.2, 0, 0.42, -7.8, -7.4)));
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 14, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    Flight set() {
        final Flight set = new Flight(new FromSheet(sheet()).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new
                Spot(0, 0, 0)));
        return set.fed(new Turbines(((Carried.ByMainAndTail) sheet().carried()).fed()));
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

    @Test
    void itTakesOffAndLetGoStaysOverItsSpot() {
        final Flight up = up();
        final Flight later = told(up, NOTHING, 10);
        assertTrue(up.nought().up() > 40, () -> "up at " + up.nought());
        assertEquals(0, later.nought().minus(up.nought()).length(), 1);
        assertEquals(WEIGHT, later.spins().getFirst().lifts(), 0.05 * WEIGHT);
        assertTrue(later.watts() > 1.1e6 && later.watts() < 1.5e6, () -> "it takes " + later.watts());
        final Spot right = later.moves().turned().turned(new Spot(1, 0, 0));
        assertTrue(right.up() > 0.02, "it hangs left side low, against its tail's push");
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
        assertEquals(258, down.spins().getFirst().rpm(), 2);
    }

    /** Fast ahead it takes as much as standing in the air and more, and half as fast far less. */
    @Test
    void itCruisesOnThePowerItHas() {
        final Flight up = up();
        final Flight fast = told(up, AHEAD, 45);
        assertEquals(81.7, fast.moves().goes().along(), 1);
        assertEquals(up.nought().up(), fast.nought().up(), 2);
        assertTrue(fast.watts() > 1.5e6 && fast.watts() < 2.4e6, () -> "it takes " + fast.watts());
        assertTrue(told(up, new Asked(0.45, 0, 0, 0), 30).watts() < 0.8 * up.watts());
    }

    /** As fast as it goes, it stops of itself, and the air coming up through its rotor does not run away with that. */
    @Test
    void letGoAtSpeedItStopsAsHighAsItWas() {
        final Flight fast = told(up(), AHEAD, 40);
        assertTrue(fast.moves().goes().along() > 78);
        Flight stopped = fast;
        for (int k = 0; k < 90; k++) {
            stopped = told(stopped, NOTHING, 0.5);
            final Flight now = stopped;
            assertTrue(now.spins().getFirst().rpm() < 280, () -> "its rotor turns at " + now.spins().getFirst().rpm());
            assertEquals(fast.nought().up(), now.nought().up(), 3);
        }
        assertEquals(0, stopped.moves().goes().length(), 0.6);
        assertEquals(head(fast), head(stopped), 3);
    }

    @Test
    void itTurnsAboutAndKeepsPointingWhereItIsLetGo() {
        final Flight up = up();
        final Flight round = told(told(up, new Asked(0, 0, 0, 1), 3), NOTHING, 6);
        assertTrue(head(round) > 60 && head(round) < 130, () -> "it points to " + head(round));
        assertEquals(head(round), head(told(round, NOTHING, 5)), 1);
    }

    /** Told to turn as it goes, it leans into that and comes round, no lower and hardly slower. */
    @Test
    void fastItLeansIntoABend() {
        final Flight fast = told(up(), AHEAD, 35);
        final Flight in = told(fast, new Asked(1, 0, 0, 1), 8);
        final Spot right = in.moves().turned().turned(new Spot(1, 0, 0));
        assertTrue(Math.toDegrees(Math.asin(-right.up())) > 20, () -> "its right is " + right);
        assertTrue(head(in) - head(fast) > 25, () -> "it points to " + head(in));
        assertEquals(fast.nought().up(), in.nought().up(), 3);
        assertTrue(in.moves().goes().length() > 0.85 * fast.moves().goes().length());
    }

    /** No engine running, the air coming up through its rotor keeps that turning as it glides down. */
    @Test
    void withNoEngineItsRotorWindmills() {
        final Flight on = told(told(up(), UP, 25), new Asked(0.45, 0, 0, 0), 20);
        final Flight off = told(on.fed(on.supply().switched(new Switched(false))), new Asked(0.45, 0, 0, 0), 12);
        assertEquals(0, off.watts(), 1_000);
        assertTrue(off.spins().getFirst().rpm() > 235, () -> "its rotor turns at " + off.spins().getFirst().rpm());
        final double sinks = -off.moves().goes().up();
        assertTrue(sinks > 7 && sinks < 14, () -> "it sinks with " + sinks);
        assertTrue(off.over().up() > 0.9);
    }

    /** Coming down as it goes along, its blades come into what they left in the air; standing or cruising, not. */
    @Test
    void comingDownAsItGoesItsBladesSlap() {
        final Flight up = told(up(), UP, 15);
        final Flight along = told(up, new Asked(0.35, 0, 0, 0), 25);
        assertTrue(up.slaps(0) < 0.1 && along.slaps(0) < 0.2, () -> up.slaps(0) + ", " + along.slaps(0));
        assertTrue(told(along, new Asked(0.35, 0, -1, 0), 8).slaps(0) > 0.5, () -> "it slaps "
                + told(along, new Asked(0.35, 0, -1, 0), 8).slaps(0));
    }

    @Test
    void nearTheGroundItTakesLessToStandInTheAir() {
        final Flight low = told(told(set(), UP, 1.2), NOTHING, 12);
        assertTrue(low.nought().up() > 0.3 && low.nought().up() < 6, () -> "at " + low.nought());
        assertTrue(low.watts() < 0.96 * up().watts(), () -> "it takes " + low.watts());
    }

    /** One way of helping is put in another's place and the other two do not notice. */
    @Test
    void howItGoesOverTheGroundIsChangedByItself() {
        final OverGround leaning = new OverGround() {

            @Override
            public Spot hurries(final Moment now, final Asked asked) {
                return now.ahead().times(2 * asked.ahead());
            }

            @Override
            public Kept keeps(final Moment now, final Asked asked, final double seconds) {
                return now.kept();
            }
        };
        final Flight up = up().helped(new Helped(leaning, new ClimbSpeed(), new TurnSpeed()));
        final Flight on = told(told(up, AHEAD, 10), NOTHING, 10);
        assertTrue(on.moves().goes().along() > 12, "let go, it goes on");
        assertEquals(up.nought().up(), on.nought().up(), 2);
        assertEquals(0, head(on), 3);
    }
}
