package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Starter;
import melons.innocent.powertrain.running.Stood;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine hauling through its gearbox on the test stand: what the wheels get is what the engine makes, geared. */
class HaulStandTest {

    private static final double STEP = 1.0 / 120;
    private final Motor motor = new Motor("one", new Pulling(List.of(new Pulling.At(600, 1_400),
            new Pulling.At(1_000, 2_500), new Pulling.At(1_400, 2_500), new Pulling.At(2_100, 1_150))), 600, 2_100, 110,
            0.07, 4, new Starter(380, 200, 150));
    private final Ladder ladder = new Ladder(12.0, 8.0, 5.5, 3.8, 2.6, 1.8, 1.3, 1.0);
    private final Gears box = new Gears.OneClutch(ladder, new Clutch(3_800, 0.25, 0, 0.5), 0.25, 0.25, true);
    private final Cart cart = new Cart(30_000, 0.5 / 2.5, 5, 1_800, 120_000, 150_000, 0.9, 0, 0);
    private final Retarder brake = new Retarder(new Pulling(List.of(new Pulling.At(900, 300),
            new Pulling.At(2_100, 800))), 900);

    /** It on the stand, the cart's brakes {@code on} and its road rising {@code slope}. */
    private HaulStand stand(final double on, final double slope) {
        return new HaulStand(motor, Optional.of(brake), box, new Shifting(1_250, 1_600, 950, 1_100, 3, 1),
                cart.with(on, slope));
    }

    private List<Hauled> run(final HaulStand stand, final Hauled from, final HaulAsked asked, final double seconds) {
        final List<Hauled> all = new ArrayList<>(List.of(from));
        for (int k = 0; k < Math.round(seconds / STEP); k++) {
            all.add(stand.stepped(all.getLast(), asked, STEP));
        }
        return all;
    }

    private List<Hauled> run(final Hauled from, final double throttle, final double slope, final double seconds) {
        return run(stand(0, slope), from, new HaulAsked(true, throttle, 0), seconds);
    }

    private Hauled idling() {
        return run(stand(1, 0), new Hauled(), new HaulAsked(true, 0, 0), 4).getLast();
    }

    /** Idling, its clutch is open: it does not creep, nor roll back down a hill. */
    @Test
    void itIdlesStandingWithItsClutchOpen() {
        for (final double slope : new double[] {0, 0.08}) {
            final Hauled now = run(idling(), 0, slope, 3).getLast();
            assertTrue(now.stood().engine().fires());
            assertEquals(600, now.stood().engine().revs(), 5);
            assertEquals(0, now.speed());
            assertEquals(0, now.stood().taken());
        }
    }

    /** Off through every gear it needs to its top one: never stalled, never far over its limit, never slowed much. */
    @Test
    void itPullsAwayThroughItsGears() {
        final List<Hauled> all = run(idling(), 1, 0, 120);
        double fastest = 0;
        for (final Hauled now : all) {
            assertTrue(now.stood().engine().revs() > 550, "it nearly stalls: " + now);
            assertTrue(now.stood().engine().revs() < 1.03 * motor.limit(), "it runs away: " + now);
            assertTrue(now.speed() > fastest - 0.5, "it loses its way: " + now);
            fastest = Math.max(fastest, now.speed());
        }
        assertEquals(ladder.top(), all.getLast().box().gear());
        assertTrue(all.getLast().box().locked());
    }

    /** While one gear is out and the next not in, nothing holds the engine; then it is taken up at the next's speed. */
    @Test
    void itLetsGoOfTheEngineToChange() {
        final List<Hauled> all = run(idling(), 1, 0, 60);
        int changes = 0;
        for (int k = 1; k < all.size(); k++) {
            final Hauled now = all.get(k);
            final Hauled was = all.get(k - 1);
            if (now.box().stage() == Hauled.Stage.MATCHING && was.box().stage() == Hauled.Stage.MATCHING) {
                assertEquals(0, now.stood().taken());
                assertEquals(0, now.pushes());
            }
            if (now.box().locked()) {
                assertEquals(cart.turned(now.speed(), ladder.ratio(now.box().gear())), now.stood().engine().revs(),
                        1e-6);
            }
            if (was.box().changing() && !now.box().changing()) {
                changes++;
                assertEquals(now.box().next(), now.box().gear());
            }
        }
        assertTrue(changes >= 5 && changes <= ladder.top(), changes + " changes");
    }

    /** Settled on a climb, all the engine makes goes into lifting it, but what is lost on the way. */
    @Test
    void onAClimbItSettlesWhereItsPowerIsUsedUp() {
        final Hauled now = run(idling(), 1, 0.06, 240).getLast();
        final double makes = now.stood().makes() * now.stood().engine().revs() * Math.PI / 30;
        final double takes = cart.with(0, 0.06).against(now.speed()) * now.speed();
        assertTrue(now.box().locked());
        assertEquals(makes * cart.passes(), takes, 0.02 * takes);
        final Hauled steeper = run(now, 1, 0.12, 60).getLast();
        assertTrue(steeper.box().gear() < now.box().gear() && steeper.speed() < now.speed(), "a lower gear");
        assertTrue(steeper.box().locked());
    }

    /** Down a hill its own brake holds it back, in a gear that turns it fast. */
    @Test
    void itsOwnBrakeHoldsItDownAHill() {
        final Hauled quick = run(idling(), 1, 0, 25).getLast();
        final Hauled free = run(quick, 0, -0.03, 15).getLast();
        final Hauled held = run(stand(0, -0.03), quick, new HaulAsked(true, 0, 1), 15).getLast();
        assertTrue(held.speed() < free.speed() - 1, held.kmh() + " against " + free.kmh());
        assertEquals(1, held.stood().braking());
        assertTrue(held.stood().engine().revs() > 1_300 && held.stood().taken() < -400, held + "");
    }

    /** Brought to a stand, it goes down its gears and lets go of the engine before that is stalled. */
    @Test
    void itStopsWithoutStallingTheEngine() {
        final List<Hauled> all = run(stand(0.3, 0), run(idling(), 1, 0, 40).getLast(),
                new HaulAsked(true, 0, 0), 30);
        all.forEach(now -> assertTrue(now.stood().engine().revs() > 540, "dragged under its idle: " + now));
        assertEquals(0, all.getLast().speed());
        assertFalse(all.getLast().box().locked());
        assertTrue(all.getLast().stood().engine().fires());
    }

    /** From one stand to the other the engine goes on as it was. */
    @Test
    void itTakesAnEngineAsItIsOnTheOtherStand() {
        final EngineStand other = new EngineStand(motor, Optional.empty());
        Stood stood = new Stood();
        for (int k = 0; k < 480; k++) {
            stood = other.stepped(stood, new StandAsked(true, 0.4, 0, new StandLoad()), STEP);
        }
        final Hauled now = stand(0, 0).stepped(new Hauled(stood), new HaulAsked(true, 0.4, 0), STEP);
        assertEquals(stood.engine().revs(), now.stood().engine().revs(), 10);
        assertTrue(now.stood().turned() > stood.turned());
    }

    @Test
    void gearsAreGivenFromTheLowestUp() {
        assertThrows(IllegalArgumentException.class, () -> new Ladder(1.0, 2.0));
        assertThrows(IllegalArgumentException.class, () -> new Ladder(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Shifting(1_000, 2_000, 1_200, 1_300, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new HaulAsked(true, 2, 0));
    }
}
