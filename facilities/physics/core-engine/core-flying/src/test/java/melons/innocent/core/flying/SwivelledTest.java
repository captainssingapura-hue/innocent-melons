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
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Wing;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Feathered;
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

/** An aircraft whose rotors swivel, from standing to flying on its wings and back. */
class SwivelledTest {

    private static final int RATE = 120;
    private static final double WEIGHT = 19_000 * 9.81;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e7, -2_000, -1e7),
            new Spot(1e7, 0, 1e7))), new Frame()).scene();
    private long ticks;

    private Feathered rotor(final int side) {
        return new Feathered(new Fan(new Spot(side * 7.1, 6.6, 0), new Spot(0, 1, 0), 5.8, 3, 1.9, -0.1, side, 700,
                4_500, 135_000), 1.15, 41.6);
    }

    private List<Wing> wings() {
        final Section wing = new Section(5.9, Math.toRadians(-3), Math.toRadians(17), 0.011, -0.05);
        final Section plain = new Section(5.8, 0, Math.toRadians(16), 0.009, 0);
        final List<Hinge> rudder = List.of(new Hinge(Hinge.By.YAW, 0.1, 0.95, 0.3, Math.toRadians(20), Math.toRadians(
                20)));
        return List.of(new Wing(new Spot(0, 3.83, 0.57), new Spot(6.9, 3.83, 0.57), 2.5, 2.5, Math.toRadians(2), wing,
                true, false, List.of(new Hinge(Hinge.By.FLAPS, 0.15, 0.56, 0.27, Math.toRadians(35), 0), new Hinge(
                        Hinge.By.ROLL, 0.58, 0.93, 0.27, Math.toRadians(20), Math.toRadians(20)))), new Wing(new
                                Spot(0, 3.6, -9.25), new Spot(2.8, 3.6, -9.25), 1.4, 1.4, 0, plain, true, true, List.of(
                                        new Hinge(Hinge.By.PITCH, 0.05, 0.95, 0.35, Math.toRadians(20), Math.toRadians(
                                                25)))), new Wing(new Spot(-2.8, 2.95, -9), new Spot(-2.8, 5.2, -9.1),
                                                        1.7, 1.3, 0, plain, false, true, rudder), new Wing(new Spot(2.8,
                                                                2.95, -9), new Spot(2.8, 5.2, -9.1), 1.7, 1.3, 0,
                                                                plain, false, true, rudder));
    }

    private Sheet sheet() {
        final Turbine fed = new Turbine(2, 4_586_000, 9_172_000, 4_000);
        return new Sheet(new Weight(19_000, 2.6, 23_900, 2.5, List.of(new Lump("left pod", 1_900, new Spot(-7.1, 4.1,
                0)), new Lump("right pod", 1_900, new Spot(7.1, 4.1, 0)))), new Carried.ByRotors(rotor(-1), rotor(1),
                        new Spot(7.1, 3.95, 0), Math.toRadians(97.5), new Hub(0.18, 30_000, 0.06, 0.25), wings(), new
                                Flown(128, 12, 15, 12, 4, 0.6, Math.toRadians(12), Math.toRadians(45)), fed, legs()),
                Optional.of(new Power(fed.limit(), 0, 3.2, 0)), List.of(new Block(Block.Sort.BODY, "fuselage", 2.5,
                        0.75, 3.3, -6.9, 5.4), new Block(Block.Sort.CABIN, "cockpit", 2, 1, 2.7, 5.4, 7), new Block(
                                Block.Sort.BODY, "tail", 1.5, 2.2, 3.5, -10.2, -6.9)));
    }

    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-1.45, 0.45, -2.25), 0.45, 0.13, 0.32, false, true), new Leg(new Spot(1.45,
                0.45, -2.25), 0.45, 0.13, 0.32, false, true), new Leg(new Spot(0, 0.37, 4.55), 0.37, 0.1, 0.28, true,
                        false));
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 20, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight set() {
        return new Flight(new FromSheet(sheet()).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new Spot(0, 0,
                0))).fed(new Turbines(((Carried.ByRotors) sheet().carried()).fed()));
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
        return told(told(set(), UP, 10), NOTHING, 14);
    }

    private double pods(final Flight now) {
        return Math.toDegrees(((MovedBy.Swivelled) now.craft().by()).up());
    }

    private double head(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    private double lifts(final Flight now) {
        return now.spins().stream().mapToDouble(Spin::lifts).sum();
    }

    @Test
    void itStandsInTheAirOnItsRotorsAlone() {
        final Flight up = up();
        final Flight later = told(up, NOTHING, 8);
        assertTrue(up.nought().up() > 40, () -> "up at " + up.nought());
        assertEquals(0, later.nought().minus(up.nought()).length(), 1);
        assertEquals(90, pods(later), 1);
        assertEquals(WEIGHT, lifts(later), 0.03 * WEIGHT);
        assertEquals(1, later.over().up(), 0.002);
    }

    @Test
    void itTurnsAboutEitherWayAndGoesAside() {
        final Flight up = up();
        for (final double way : new double[] {-1, 1}) {
            final Flight turning = told(up, new Asked(0, 0, 0, way), 3);
            assertTrue(way * head(turning) > 40, () -> "it points to " + head(turning));
            assertEquals(0, told(turning, NOTHING, 6).nought().minus(up.nought()).length(), 1.5);
            assertEquals(way * 15, told(up, new Asked(0, way, 0, 0), 12).moves().goes().across(), 1);
        }
    }

    /** Its pods come ahead as its wings come to carry it, till its rotors only pull. */
    @Test
    void toldAheadItComesToFlyOnItsWings() {
        final Flight up = up();
        final Flight between = told(up, AHEAD, 30);
        assertTrue(pods(between) > 35 && pods(between) < 75, () -> "its pods stand at " + pods(between));
        final Flight fast = told(between, AHEAD, 55);
        assertEquals(0, pods(fast), 0.5);
        assertEquals(128, fast.moves().goes().length(), 2);
        assertTrue(lifts(fast) < 0.4 * WEIGHT, () -> "its rotors pull with " + lifts(fast));
        assertEquals(up.nought().up(), fast.nought().up(), 15);
        final Flight bends = told(fast, new Asked(1, 0, 0, 1), 8);
        assertTrue(head(bends) > 15 && bends.over().up() < 0.95, () -> "it points to " + head(bends));
    }

    /** From there it slows down, its pods coming up again, and stands in the air as high as it was. */
    @Test
    void letGoItComesBackToStandInTheAir() {
        final Flight fast = told(up(), AHEAD, 70);
        final Flight stood = told(fast, NOTHING, 90);
        assertEquals(90, pods(stood), 3);
        assertEquals(0, stood.moves().goes().length(), 1);
        assertEquals(fast.nought().up(), stood.nought().up(), 12);
    }

    @Test
    void itComesDownSoftlyAndStands() {
        Flight now = up();
        double fast = 0;
        while (!now.stands() && ticks < 120 * RATE) {
            now = told(now, DOWN, 1.0 / RATE);
            // till its wheels bear it
            fast = now.nought().up() > 0.02 ? -now.moves().goes().up() : fast;
        }
        final double touched = fast;
        assertTrue(touched < 1.2, () -> "it came down with " + touched);
        final Flight down = told(now, NOTHING, 5);
        assertEquals(0, down.nought().up(), 0.03);
        assertEquals(0, down.moves().goes().length(), 0.01);
    }

    /** Either of its engines turns both rotors. */
    @Test
    void onOneEngineItStaysUp() {
        final Flight up = up();
        final Flight one = told(up.fed(up.supply().switched(new Switched(true, List.of(0), true))), NOTHING, 10);
        assertEquals(up.nought().up(), one.nought().up(), 1);
        assertEquals(1, one.over().up(), 0.01);
    }

    /** With none it glides on its wings, straight and level across, sinking slowly. */
    @Test
    void withNoEngineItGlidesOnItsWings() {
        final Flight fast = told(told(up(), UP, 20), AHEAD, 70);
        final Flight off = told(fast.fed(fast.supply().switched(new Switched(false))), new Asked(0.45, 0, -1, 0), 10);
        assertEquals(0, off.watts(), 1_000);
        assertTrue(-off.moves().goes().up() < 9, () -> "it sinks with " + -off.moves().goes().up());
        assertTrue(off.moves().goes().length() > 90);
        assertTrue(off.over().up() > 0.99);
    }

    /** On the ground it rolls on its wheels, its pods up. */
    @Test
    void itRollsAlongTheGround() {
        final Flight rolls = told(told(set(), NOTHING, 2), AHEAD, 10);
        assertTrue(rolls.nought().along() > 15, () -> "it came to " + rolls.nought());
        assertEquals(0, rolls.nought().up(), 0.1);
        assertEquals(90, pods(rolls), 0.1);
    }

    /** Set down anew from flying on its wings, its pods are up again. */
    @Test
    void setDownAnewItsPodsAreUp() {
        final Flight fast = told(up(), AHEAD, 70);
        assertEquals(90, pods(fast.set(set().moves(), fast.supply(), 9.81, fast.round())), 1e-9);
    }
}
