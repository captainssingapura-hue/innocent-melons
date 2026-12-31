package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.air.Air;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Flown;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Weight;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aircraft on rotors that do not tilt, from standing to landing. */
class FlyingTest {

    private static final int RATE = 120;
    private static final Asked UP = new Asked(0, 0, 1, 0);
    private static final Asked DOWN = new Asked(0, 0, -1, 0);
    private static final Asked NOTHING = new Asked();

    private final Hold hold = new Hold(1, 0.1, 0.72, 0.1, 0.015, 0);
    private final Flying engine = new Flying(new Explaining(true));
    private Scene scene = ground(0);
    private long ticks;
    private Why.Worked why;

    /** Ground through nothing that rises {@code steep} for each metre along. */
    private Scene ground(final double steep) {
        return box(new Scene(), "land", new Spot(-500, -20, -500), new Spot(500, 0, 500), new Turn(new Spot(1, 0, 0),
                -Math.atan(steep)));
    }

    private Scene box(final Scene in, final String name, final Spot least, final Spot most, final Turn turned) {
        return in.changes().rooted(name, new Plain(new Bounds(least.times(100), most.times(100))), new Frame(new Spot(0,
                0, 0), turned)).scene();
    }

    private Sheet sheet(final int many) {
        final List<Fan> fans = new ArrayList<>();
        for (int k = 0; k < many; k++) {
            final double round = 2 * Math.PI * (k + 0.5) / many;
            final int way = k % 2 == 0 ? 1 : -1;
            final Spot out = new Spot(Math.sin(round), 0, Math.cos(round));
            // leant a little the way that turning it helps to turn the aircraft
            final Spot faces = new Spot(0, 1, 0).plus(new Spot(-out.along(), 0, out.across()).times(0.07 * way)).unit();
            fans.add(new Fan(out.times(2.12).plus(new Spot(0, 1.95, 0)), faces, 1.2 * Math.sqrt(4.0 / many), 3, 0.36,
                    0.23, way, 14, 1.3, 240));
        }
        return new Sheet(new Weight(420, 0.95, 420, 0.95), new Carried.ByFans(fans, new Flown(25, 8, 10, 4, 3, 1, Math
                .toRadians(28))), Optional.of(new Power(95_000, 0, 1.6, 0)), List.of(
                        new Block(Block.Sort.BODY, "pod", 0.9, 0.35, 1.7, -1.3, 1.2),
                        new Block(Block.Sort.UNDER, "left skid", new Spot(-0.95, 0, -1.2), new Spot(-0.85, 0.1, 1.2)),
                        new Block(Block.Sort.UNDER, "right skid", new Spot(0.85, 0, -1.2), new Spot(0.95, 0.1, 1.2)),
                        new Block(Block.Sort.WING, "rotors", 5, 1.85, 2, -2.5, 2.5)));
    }

    private Flight set(final Sheet sheet, final Spot at, final Turn turned) {
        return new Flight(new FromSheet(sheet).craft(), at, turned, 9.81, round(at));
    }

    private Flight flown(final double seconds) {
        return told(set(sheet(4), new Spot(0, 0.2, 0), new Turn()), UP, seconds);
    }

    private Solids round(final Spot at) {
        return new Solids(scene, at, 9, "land"::equals, of -> hold);
    }

    private Flight told(final Flight from, final Asked asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            final Explained<Machine, Flight, Why> next = engine.simulated(now.in(round(now.moves().at())), new Tick(
                    ticks++, RATE), List.of(asked));
            now = next.state();
            why = (Why.Worked) next.why();
        }
        return now;
    }

    @Test
    void itTakesOffAndLetGoStandsStillInTheAir() {
        final Flight climbing = flown(8);
        assertTrue(climbing.nought().up() > 20, () -> "it is up at " + climbing.nought());
        final Flight stopped = told(climbing, NOTHING, 5);
        final Flight later = told(stopped, NOTHING, 10);
        assertEquals(0, later.nought().minus(stopped.nought()).length(), 0.1);
        assertTrue(later.over().up() > 0.9999);
        assertEquals(420 * 9.81, why.lifts(), 20);
        assertTrue(later.watts() > 45_000 && later.watts() < 70_000, () -> "hovering it takes " + later.watts());
    }

    @Test
    void itComesDownSoftlyAndRestsWithItsRotorsStopped() {
        Flight now = told(flown(5), DOWN, 4);
        double hardest = 0;
        while (!now.stands() && ticks < 60 * RATE) {
            now = told(now, DOWN, 1.0 / RATE);
            hardest = Math.max(hardest, -now.moves().goes().up());
        }
        assertTrue(-now.moves().goes().up() < 0.7);
        final Flight down = told(now, NOTHING, 12);
        assertEquals(0, down.nought().up(), 0.03);
        assertTrue(down.over().up() > 0.999 && down.rpm() == 0);
        assertTrue(why.rests(), "and is not worked out any more");
    }

    /** Told where to be over the ground, not in the air. */
    @Test
    void inAWindItStandsStillOverTheGroundLeaningIntoIt() {
        final Flight up = flown(5);
        final Flight held = told(up.in(up.round(), new Air(Air.USUAL, new Spot(8, 0, 0))), NOTHING, 20);
        final Flight later = told(held, NOTHING, 5);
        assertEquals(0, later.nought().minus(held.nought()).length(), 0.2);
        assertTrue(later.over().across() < -0.005, () -> "leaning " + later.over());
    }

    @Test
    void inThinAirItTakesMoreToHoldItUp() {
        final Flight up = told(flown(8), NOTHING, 5);
        final Flight thin = told(up.in(up.round(), new Air(0.8, new Spot(0, 0, 0))), NOTHING, 5);
        assertTrue(thin.watts() > 1.15 * up.watts(), () -> thin.watts() + " and not " + up.watts());
        assertEquals(up.nought().up(), thin.nought().up(), 0.6);
    }

    @Test
    void itGoesTheWayItIsToldAndNoOther() {
        final Flight ahead = told(flown(5), new Asked(1, 0, 0, 0), 14);
        assertEquals(25, ahead.moves().goes().along(), 1);
        assertEquals(0, ahead.moves().goes().across(), 0.2);
        assertEquals(0, ahead.moves().goes().up(), 0.3);
        final Flight aside = told(told(ahead, NOTHING, 10), new Asked(0, 1, 0, 0), 8);
        assertEquals(10, aside.moves().goes().across(), 0.7);
        assertEquals(0, aside.moves().goes().along(), 0.4);
    }

    @Test
    void itTurnsAboutWhereItStands() {
        final Flight up = told(flown(5), NOTHING, 3);
        final Flight round = told(up, new Asked(0, 0, 0, 1), 6);
        assertEquals(1, round.moves().spins().up(), 0.1);
        assertTrue(round.nought().minus(up.nought()).length() < 0.5);
        assertTrue(told(up, new Asked(0, 0, 0, 1), 1).ahead().across() > 0.05, "to its right");
    }

    @Test
    void whateverItMeetsKeepsItOut() {
        scene = box(scene, "wall", new Spot(-40, 0, 30), new Spot(40, 60, 31), new Turn());
        final Flight now = told(flown(5), new Asked(1, 0, 0, 0), 12);
        assertTrue(now.moves().at().along() < 30, () -> "it came to " + now.moves().at());
    }

    /** Its skids on the ground a moment at speed, its motors are not let run down. */
    @Test
    void brushingACrestAtSpeedItFliesOn() {
        final Asked on = new Asked(1, 0, 0, 0);
        final Flight fast = told(flown(4), on, 5);
        final double low = fast.nought().up() - 0.1;
        scene = box(scene, "crest", new Spot(-40, 0, 80), new Spot(40, low, 90), new Turn());
        Flight now = fast;
        int touched = 0;
        for (int k = 0; k < 10 * RATE; k++) {
            now = told(now, on, 1.0 / RATE);
            touched += why.scrapes() > 0 ? 1 : 0;
        }
        assertTrue(touched > 0, "it brushed the crest, " + low + " m up");
        final Flight after = now;
        assertTrue(!after.stands() && after.nought().along() > 100, () -> "it flies on, at " + after.nought());
    }

    /** Hardly enough to stand in the air with goes to that before it goes to getting on. */
    @Test
    void withLittlePowerItKeepsItsHeightAndGoesOnMoreSlowly() {
        final Flight up = told(flown(5), NOTHING, 3);
        final Flight on = told(up.fed(new Supply.Unending(1.05 * up.watts())), new Asked(1, 0, 0, 0), 6);
        assertEquals(up.nought().up(), on.nought().up(), 1);
        assertTrue(on.over().up() > Math.cos(Math.toRadians(20)), () -> "leans as " + on.over());
        assertTrue(on.moves().goes().along() > 5, () -> "goes " + on.moves().goes());
    }

    @Test
    void withNoneItFalls() {
        final Flight up = told(flown(8), NOTHING, 3);
        assertTrue(told(up.fed(new Supply.Unending(0)), UP, 2).moves().goes().up() < -5);
    }

    @Test
    void knockedOverInTheAirItComesUprightAgain() {
        final Flight up = told(flown(12), NOTHING, 3);
        final Moves moves = up.moves();
        final Flight over = new Flight(up.craft(), new Moves(moves.at(), new Turn(new Spot(0, 0, 1),
                Math.toRadians(70)), moves.goes(), new Spot(0, 0, 0)), up.spins(), up.supply(), NOTHING, false, 0, 0,
                        9.81, up.round(), up.below(), up.air(), up.helped(), new Kept(), up.controls(), up.rolls(),
                                up.slung());
        final Flight after = told(over, NOTHING, 12);
        assertTrue(after.over().up() > 0.999 && after.nought().up() > 5, () -> after.over() + " at " + after.nought());
    }

    /** Left on its skids on a slope it is there when one comes back. */
    @Test
    void itStandsOnASlope() {
        scene = ground(0.15);
        final Flight set = told(set(sheet(4), new Spot(0, 0.2, 0), new Turn(new Spot(1, 0, 0), -Math.atan(0.15))),
                NOTHING, 3);
        final Flight later = told(set, NOTHING, 5);
        assertEquals(0, later.nought().minus(set.nought()).length(), 0.02);
        assertTrue(why.rests());
    }

    @Test
    void eightRotorsAreSharedTheWorkOfAsFourAre() {
        final Flight up = told(told(set(sheet(8), new Spot(0, 0.2, 0), new Turn()), UP, 6), NOTHING, 5);
        assertTrue(up.nought().up() > 10 && up.over().up() > 0.9999);
        assertTrue(up.moves().goes().length() < 0.05);
    }

    @Test
    void rotorsInOneLineCannotKeepItUpright() {
        final List<Fan> fans = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            fans.add(new Fan(new Spot(0, 0, 3.0 * k), new Spot(0, 1, 0), 1, 2, 0.3, 0.2, k % 2 == 0 ? 1 : -1, 10, 1,
                    200));
        }
        assertThrows(IllegalArgumentException.class, () -> new Shared(fans, 0.09).shares());
    }

    /** Coming down as fast as its wash, a rotor is in it; much faster, or going aside, it is out of it. */
    @Test
    void sinkingFastIntoItsOwnWashItLosesLift() {
        final Craft craft = new FromSheet(sheet(4)).craft();
        assertTrue(lifts(craft, new Spot(0, -9, 0)) < 0.95 * lifts(craft, new Spot(0, 0, 0)));
        assertTrue(lifts(craft, new Spot(12, -9, 0)) > lifts(craft, new Spot(0, 0, 0)));
    }

    /** How hard one rotor lifts, turning as it does hovering, all of the craft going so. */
    private double lifts(final Craft craft, final Spot goes) {
        final Turning one = new Turning(craft.fans().getFirst(), craft.disc(0, 1.2), new Spin(140, 0, 0));
        final var body = new melons.innocent.core.free.Body(craft.mass(), craft.turning(), new Moves(new Spot(0, 0, 0),
                new Turn(), goes, new Spot(0, 0, 0)));
        one.begun(body, 1_000);
        one.turned(body, 1, 1.0 / 480);
        return one.spin().lifts();
    }
}
