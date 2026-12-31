package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.air.Air;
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
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Gasbag;
import melons.innocent.core.vehicles.Hinge;
import melons.innocent.core.vehicles.Leg;
import melons.innocent.core.vehicles.Piston;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Section;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import melons.innocent.core.vehicles.Wing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What gas holds up, and propellers take along. */
class BuoyedTest {

    private static final int RATE = 120;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(1, 0, 0, 0);

    private final Flying engine = new Flying(new Explaining(true));
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e7, -2_000, -1e7),
            new Spot(1e7, 0, 1e7))), new Frame()).scene();
    private long ticks;

    private Feathered propeller(final double across, final double up, final double along, final Spot faces,
                                final double reach, final int way) {
        return new Feathered(new Fan(new Spot(across, up, along), faces, reach, 3, 0.6 * reach, 0, way, 40, 8, 1_500),
                0.8, 131);
    }

    private Sheet sheet() {
        final Piston fed = new Piston(447_000, 500);
        final Spot ahead = new Spot(0, 0, 1);
        return new Sheet(new Weight(10_600, 8.3, 10_690, 8.3, List.of()), new Carried.ByGas(new Gasbag(new Spot(0, 10.3,
                0), 75, 7.08, 10_320, 0.75), propeller(-9, 9.5, 8, ahead, 1.35, 1), propeller(9, 9.5, 8, ahead, 1.35,
                        -1), propeller(0, 10.3, -37.5, ahead, 1.35, 1), propeller(0, 10.3, -35.5, new Spot(1, 0, 0),
                                1.1, 1), Math.toRadians(90), Math.toRadians(30), fins(), new Flown(34.7, 4, 1, 5, 2.5,
                                        0.07, 0.2, 0.3), fed, legs()), Optional.of(new Power(fed.limit(), 0, 11.3, 0)),
                                                List.of( new Block(Block.Sort.BODY, "bag", 14.16, 3.22, 17.38, -37.5,
                                                        37.5), new Block(Block.Sort.CABIN, "gondola", 2.3, 0.9, 3.2, 4,
                                                                14)));
    }

    private List<Wing> fins() {
        final Section plain = new Section(5.8, 0, Math.toRadians(20), 0.009, 0);
        final double deg = Math.toRadians(20);
        return List.of(new Wing(new Spot(0, 13.2, -31.5), new Spot(0, 17.4, -32), 7, 5, 0, plain, false, false, List.of(
                new Hinge(Hinge.By.YAW, 0.05, 0.95, 0.3, deg, deg))), new Wing(new Spot(2.5, 8.85, -31.5), new
                        Spot(6.15, 6.75, -32), 7, 5, 0, plain, true, false, List.of(new Hinge(Hinge.By.PITCH, 0.05,
                                0.95, 0.3, deg, deg))));
    }

    private List<Leg> legs() {
        return List.of(new Leg(new Spot(-0.4, 0.35, 5), 0.35, 0.12, 0.35, false, true), new Leg(new Spot(0.4, 0.35, 5),
                0.35, 0.12, 0.35, false, true), new Leg(new Spot(0, 0.35, -30), 0.35, 0.12, 0.35, true, false));
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 20, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight set() {
        return new Flight(new FromSheet(sheet()).craft(), new Spot(0, 0.05, 0), new Turn(), 9.81, round(new Spot(0, 0,
                0))).fed(new Pistons(((Carried.ByGas) sheet().carried()).fed()));
    }

    private Flight told(final Flight from, final Asked asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = engine.simulated(now.in(round(now.moves().at())), new Tick(ticks++, RATE), List.of(asked)).state();
        }
        return now;
    }

    private double head(final Flight now) {
        return Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along()));
    }

    private double nose(final Flight now) {
        return Math.toDegrees(Math.asin(now.ahead().up()));
    }

    private double front(final Flight now) {
        return Math.toDegrees(((MovedBy.Floating) now.craft().by()).front());
    }

    private double fast(final Flight now) {
        return now.moves().goes().length();
    }

    /** Up in the air and standing still there. */
    private Flight up() {
        return told(told(set(), UP, 16), NOTHING, 50);
    }

    @Test
    void itStandsOnTheGroundTillItIsToldUp() {
        final Flight stands = told(set(), NOTHING, 5);
        assertTrue(stands.stands());
        assertEquals(0, fast(stands), 0.02);
        assertEquals(0, stands.spins().stream().mapToDouble(Spin::lifts).sum(), 1);
        assertTrue(told(stands, UP, 10).nought().up() > 4);
    }

    /** Its propellers hold no more than what it is heavier than its gas lifts. */
    @Test
    void itStandsInTheAirOnItsGasAndALittlePull() {
        final Flight up = up();
        final Flight later = told(up, NOTHING, 10);
        assertEquals(0, later.nought().minus(up.nought()).length(), 4);
        assertEquals(up.nought().up(), later.nought().up(), 0.3);
        assertEquals(280 * 9.81, later.spins().subList(0, 3).stream().mapToDouble(Spin::lifts).sum(), 300);
        assertTrue(front(later) > 60, () -> "those at its sides point " + front(later));
        assertTrue(later.watts() < 80_000, () -> "it takes " + later.watts());
    }

    @Test
    void itTurnsAboutEitherWayWhereItIs() {
        final Flight up = up();
        for (final double way : new double[] {-1, 1}) {
            final Flight turned = told(up, new Asked(0, 0, 0, way), 20);
            assertTrue(way * head(turned) > 50, () -> "it points to " + head(turned));
            assertEquals(0, turned.nought().minus(up.nought()).length(), 12);
        }
    }

    @Test
    void toldAheadItGoesAsFastAsSuchAShipDoesAndStopsAgain() {
        final Flight up = up();
        final Flight fast = told(up, AHEAD, 90);
        assertEquals(34.7, fast(fast), 1.5);
        assertEquals(up.nought().up(), fast.nought().up(), 6);
        assertTrue(front(fast) < 60, () -> "those at its sides point " + front(fast));
        final Flight still = told(fast, NOTHING, 90);
        assertEquals(0, fast(still), 0.3);
        assertEquals(fast.nought().up(), still.nought().up(), 6);
    }

    /** Fast, it is its nose that takes it up and down, and it bends leaning. */
    @Test
    void goingFastItClimbsByItsNoseAndBends() {
        final Flight fast = told(up(), AHEAD, 60);
        final Flight climbs = told(fast, new Asked(1, 0, 1, 0), 20);
        assertTrue(nose(climbs) > 6, () -> "its nose is up " + nose(climbs));
        assertEquals(5, climbs.moves().goes().up(), 0.7);
        final Flight sinks = told(fast, new Asked(1, 0, -1, 0), 20);
        assertTrue(nose(sinks) < -1 && sinks.moves().goes().up() < -1.5, () -> "its nose is up " + nose(sinks)
                + " and it goes " + sinks.moves().goes());
        final Flight bends = told(fast, new Asked(1, 0, 0, 1), 20);
        assertEquals(76, head(bends), 12);
        assertEquals(fast.nought().up(), bends.nought().up(), 6);
    }

    /** It cannot stay where it is but with its nose in the wind. */
    @Test
    void letGoItComesRoundIntoTheWindAndStaysThere() {
        final Flight up = up();
        final Air wind = new Air(1.225, new Spot(-8, 0, 0));
        final Flight held = told(up.in(up.round(), wind), NOTHING, 160);
        assertEquals(90, head(held), 4);
        assertEquals(0, fast(held), 0.4);
        assertTrue(held.nought().minus(up.nought()).length() < 8, () -> "it is at " + held.nought());
    }

    @Test
    void itComesDownSoftlyAndStands() {
        Flight now = up();
        double sank = 0;
        for (int k = 0; k < 60 * RATE && !now.stands(); k++) {
            sank = -now.moves().goes().up();
            now = told(now, DOWN, 1.0 / RATE);
        }
        assertTrue(now.stands());
        final double soft = sank;
        assertTrue(soft < 0.8, () -> "it came down at " + soft);
        assertEquals(1, told(now, DOWN, 5).over().up(), 0.002);
    }

    /** Its engines off, it is but a little heavier than the air. */
    @Test
    void withItsEnginesOffItFloatsDown() {
        final Flight up = up();
        final Flight off = told(up.fed(up.supply().switched(new Switched(false))), NOTHING, 15);
        assertTrue(off.moves().goes().up() < -0.8 && off.moves().goes().up() > -3.2, () -> "it goes " + off.moves()
                .goes());
        assertTrue(told(off, NOTHING, 60).stands());
    }

    /** Higher than its gas has room to grow, some is let out, and it is heavier. */
    @Test
    void highUpItsGasLiftsItLess() {
        final Gasbag bag = ((Carried.ByGas) sheet().carried()).bag();
        assertEquals(10_320 * 9.81, new Hull(bag, 1.225).lifts(9.81), 1);
        assertEquals(10_320 * 9.81, new Hull(bag, 0.95).lifts(9.81), 1);
        assertTrue(new Hull(bag, 0.8).lifts(9.81) < 0.9 * 10_320 * 9.81);
    }
}
