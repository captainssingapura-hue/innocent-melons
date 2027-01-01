package melons.innocent.core.onboard;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane that flies itself from strip to strip, and one taken off by hand. */
class WholeFlightTest {

    private static final int RATE = 120;
    private final Flying engine = new Flying();
    private final Airstrip.Use use = new Airstrip.Use(Math.toRadians(5), true, true);
    private final Airstrip strip = new Airstrip("Main", new Spot(0, 0, 0), new Spot(0, 0, 900), 30, use, use);
    private final Set<Phase> come = EnumSet.noneOf(Phase.class);
    private Onboard onboard;

    private Flight standing() {
        return standing(0, 20);
    }

    private Flight standing(final double across, final double along) {
        final Sheet sheet = new Small().sheet();
        final Craft craft = new FromSheet(sheet).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6), new
                Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 9_000, "land"::equals, of -> new Hold(1, 0.1, 0.8, 0.1,
                0.012, 0));
        final Craft.Standing stands = craft.standing();
        final Flight set = new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(
                across, stands.high(), along), stands.turned()), new Supply.Full(((Carried.OnWings)
                        sheet.carried()).fed()).supply(), 9.81, round);
        onboard = new Onboard(set);
        return set;
    }

    private Flight stepped(final Flight now, final By by, final Moved moved, final int step) {
        onboard = onboard.stepped(by, moved, new Readings(now), 1.0 / RATE);
        onboard.journey().ifPresent(journey -> come.add(journey.phase()));
        return engine.simulated(now, new Tick(step, RATE), List.of(onboard.controls())).state();
    }

    @Test
    void itFliesAWholeFlightAndStandsOnTheStripAgain() {
        final Flight now = flownWhole(standing(9, 140));
        assertEquals(EnumSet.complementOf(EnumSet.of(Phase.STOPS, Phase.GLIDES)), come);
        final Readings reads = new Readings(now);
        assertEquals(0, strip.way(true).beside(reads.at()), 1, "on its middle line");
        assertTrue(strip.way(true).beyond(reads.at()) > 0 && strip.way(true).beyond(reads.at()) < 450, () ->
                "stopped at " + reads.at());
        assertEquals(0, onboard.journey().orElseThrow().again());
        assertEquals(1, now.over().up(), 0.02);
    }

    private Flight flownWhole(final Flight from) {
        Flight now = held(from, new Moved(), 1);
        onboard = onboard.sent(new Route(strip.way(true), strip.way(true), 160, 50), new Readings(now));
        for (int k = 0; k < 400 * RATE && !come.contains(Phase.STANDS); k++) {
            now = stepped(now, By.WHOLE, new Moved(), k);
        }
        return now;
    }

    @Test
    void itsEngineFailedOnItsWayItGlidesDownAndStandsWhereItComesTo() {
        Flight now = held(standing(), new Moved(), 1);
        onboard = onboard.sent(new Route(strip.way(true), strip.way(true), 160, 50), new Readings(now));
        double fast = 0;
        for (int k = 0; k < 400 * RATE && !come.contains(Phase.STANDS); k++) {
            final boolean before = now.rolls().stream().noneMatch(wheel -> wheel.in() > 0);
            fast = before ? -now.moves().goes().up() : fast;
            onboard = onboard.stepped(By.WHOLE, new Moved(), new Readings(now), 1.0 / RATE);
            come.add(onboard.journey().orElseThrow().phase());
            now = engine.simulated(now, new Tick(k, RATE), List.of(new Switched(!come.contains(Phase.GOES), List.of()),
                    onboard.controls())).state();
        }
        assertTrue(come.contains(Phase.GLIDES) && come.contains(Phase.STANDS), come::toString);
        assertTrue(fast < 2.5, "down at " + fast);
        assertEquals(1, now.over().up(), 0.03);
    }

    @Test
    void thrownOffItsLineAsItRunsItGivesUpTakingOffAndStops() {
        Flight now = held(standing(), new Moved(), 1);
        onboard = onboard.sent(new Route(strip.way(true), strip.way(true), 160, 50), new Readings(now));
        int step = 0;
        while (now.moves().goes().length() < 12) {
            now = stepped(now, By.WHOLE, new Moved(), step++);
        }
        final Moves was = now.moves();
        now = now.set(new Moves(was.at().plus(new Spot(8, 0, 0)), was.turned(), was.goes(), was.spins()), now.supply(),
                9.81, now.round());
        for (int k = 0; k < 40 * RATE && !come.contains(Phase.STANDS); k++) {
            now = stepped(now, By.WHOLE, new Moved(), step++);
        }
        assertTrue(come.contains(Phase.STOPS) && !come.contains(Phase.CLIMBS), come::toString);
        assertEquals(0, now.moves().goes().length(), 0.2);
    }

    /** Fifteen knots straight across the strip. */
    @Test
    void inASideWindItComesDownOnTheStripAndStaysOnIt() {
        final Flight set = standing(9, 140);
        final Flight now = flownWhole(set.in(set.round(), new Air(Air.USUAL, new Spot(7.7, 0, 0))));
        final Readings reads = new Readings(now);
        assertEquals(0, strip.way(true).beside(reads.at()), 5, "near its middle line");
        assertTrue(come.contains(Phase.STANDS) && strip.way(true).beyond(reads.at()) < 450, () -> "stopped at " + reads
                .at());
        assertEquals(1, now.over().up(), 0.02);
    }

    private Flight held(final Flight from, final Moved moved, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE; k++) {
            now = stepped(now, By.HELPED, moved, k);
        }
        return now;
    }

    @Test
    void byHandItIsMadeFasterAndPulledUpAndLetGoItFliesOnLevel() {
        final Flight runs = held(standing(), new Moved(0, 0, 0, 1), 9);
        assertTrue(new Readings(runs).rolling() && runs.moves().goes().along() > 25, () -> "going " + runs.moves()
                .goes());
        final Flight up = held(runs, new Moved(1, 0, 0, 1), 10);
        assertTrue(new Readings(up).high() > 15, () -> "at " + up.nought());
        held(up, new Moved(), 6);
        final double high = onboard.held().high();
        final Readings on = new Readings(held(up, new Moved(), 12));
        assertEquals(high, on.high(), 3);
        assertEquals(0, on.bank(), 0.03);
    }

    /** Lined up, brought down and slowed; all else is seen to near the ground. */
    @Test
    void byHandToldOnlyToGoDownItIsLetDownSoftlyAndRunsStraight() {
        final Flight set = standing(0, 60);
        final Flight up = set.set(new Moves(new Spot(0, 40, -600), new Turn(), new Spot(0, 0, 34), new Spot(0, 0, 0)),
                set .supply(), 9.81, set.round()).in(set.round(), new Air(Air.USUAL, new Spot(4, 0, 0)));
        onboard = new Onboard(up);
        Flight now = held(up, new Moved(0, 0, 0, -1), 3);
        double sinks = 0;
        for (int k = 0; k < 60 * RATE && !new Readings(now).rolling(); k++) {
            sinks = -now.moves().goes().up();
            now = stepped(now, By.HELPED, new Moved(-1, 0, 0, 0), k);
        }
        assertTrue(new Readings(now).rolling() && sinks < 1.6, "it touches going down at " + sinks);
        final double track = new Readings(now).track();
        now = held(now, new Moved(-1, 0, 0, -1), 25);
        assertEquals(0, now.moves().goes().length(), 0.1);
        assertEquals(track, new Readings(now).heading(), 0.2);
        assertEquals(1, now.over().up(), 0.02);
    }

    @Test
    void letGoOnItsWheelsItStandsWhereItIs() {
        final Flight set = standing();
        final Flight now = held(set, new Moved(), 5);
        assertEquals(0, now.moves().goes().length(), 0.02);
        assertEquals(set.nought().along(), now.nought().along(), 0.1);
    }

    @Test
    void tooFarOffItsLineLowDownItGoesRoundAgain() {
        final Figures of = new Figures(standing().craft());
        final Route route = new Route(strip.way(true), strip.way(true), 160, 50);
        final Journey comes = new Journey(route, Phase.COMES_IN, java.util.Optional.empty(), 9, 0);
        assertEquals(Phase.COMES_IN, new Manager(of).done(comes, in(1), new Trims(), 0.01).journey().phase());
        final Journey round = new Manager(of).done(comes, in(20), new Trims(), 0.01).journey();
        assertEquals(Phase.CLIMBS, round.phase());
        assertEquals(1, round.again());
    }

    private Readings in(final double beside) {
        return new Readings(32, 32, -2, 25, 0, 0, 0, 0, 0, 0, 0, new Spot(beside, 25, -250), new Spot(0, -2, 32), new
                Spot(0, 0, 0), new Under(), false);
    }
}
