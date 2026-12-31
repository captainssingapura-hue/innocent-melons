package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.OptionalDouble;
import java.util.function.Predicate;

import melons.innocent.core.air.Air;
import melons.innocent.core.air.Weather;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Figures;
import melons.innocent.core.onboard.Levered;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.onboard.Route;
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

/** An airliner by hand, high up and low down. */
class AirlinerTest {

    private static final int RATE = 120;
    private static final double SEA = 1_500;
    private static final double HIGH = 11_000;
    private final Sheet sheet = ((Aircraft) new CarAsked().offRoad("airliner")).sheet();
    private Onboard onboard;
    private Levered set = new Levered();
    private List<Integer> failed = List.of();

    /** Flying level, so fast, that high over the sea and well clear of the ground. */
    private Flight going(final double fast, final double sea) {
        return going(sheet, fast, sea);
    }

    private Flight going(final Sheet of, final double fast, final double sea) {
        final Craft craft = new FromSheet(of).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6), new
                Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 9_000, "land"::equals, one -> new Hold(1, 0.1, 0.8,
                0.1, 0.012, 0));
        final Flight now = new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, SEA,
                0), new Turn(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new Supply.Full(((Carried.OnWings) of
                        .carried()).fed()).supply(), 9.81, round).in(round, new Air(new Weather().thick(sea), new
                                Spot(0, 0, 0)));
        onboard = new Onboard(now);
        return now;
    }

    private Flight flown(final Flight from, final Moved moved, final List<Integer> failed, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE; k++) {
            onboard = onboard.stepped(By.HELPED, moved, new Readings(now), 1.0 / RATE, set);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(true, failed),
                    onboard.controls())) .state();
        }
        return now;
    }

    private double pulls(final Flight now) {
        return ((Jets) now.supply()).pulls() / 1_000;
    }

    @Test
    void itCruisesAsFastAndAsHighAsKnownOnAboutAsMuchPull() {
        final Flight now = flown(going(233, HIGH), new Moved(), List.of(), 40);
        final Readings reads = new Readings(now);
        assertEquals(0.79, reads.mach(), 0.01);
        assertEquals(SEA, now.nought().up(), 8);
        assertEquals(40, pulls(now), 4);
        assertEquals(2_200, ((Jets) now.supply()).burnt() * 3_600, 250);
    }

    @Test
    void askedToGoFasterThereItStaysWellUnderSound() {
        final Flight now = flown(going(233, HIGH), new Moved(0, 0, 0, 1), List.of(), 40);
        assertTrue(new Readings(now).mach() < 0.83, () -> "at " + new Readings(now).mach());
    }

    @Test
    void itIsLongInSlowingItsSpoilersOpenAndThenItsFlapsAndItsLegsComeDown() {
        final Flight soon = flown(going(130, 0), new Moved(0, 0, 0, -1), List.of(), 10);
        assertTrue(soon.controls().spoils() > 0.3 && new Readings(soon).speed() > 110, () -> "at " + new Readings(soon)
                .speed());
        assertEquals(0, soon.controls().legs());
        final Flight slow = flown(flown(going(105, 0), new Moved(0, 0, 0, -1), List.of(), 30), new Moved(), List.of(),
                15);
        assertEquals(1, slow.controls().flaps(), 0.05);
        assertEquals(1, slow.controls().legs());
        assertEquals(SEA, slow.nought().up(), 15);
        assertTrue(new Readings(slow).speed() < 80 && slow.nears() < 0.5, () -> "at " + new Readings(slow).speed());
    }

    @Test
    void withOneEngineItClimbsOnStraight() {
        final Flight up = flown(flown(going(130, 0), new Moved(1, 0, 0, 0), List.of(), 10), new Moved(1, 0, 0, 0), List
                .of(1), 30);
        final Readings reads = new Readings(up);
        assertTrue(reads.climbs() > 5, () -> "climbing at " + reads.climbs());
        assertEquals(0, reads.heading(), 0.1);
        assertEquals(0, reads.bank(), 0.1);
    }

    @Test
    void withNoneItGlidesAsFarAsOneIsKnownTo() {
        final Flight now = flown(going(115, 0), new Moved(), List.of(0, 1), 30);
        final Readings reads = new Readings(now);
        assertEquals(17, reads.speed() / -reads.climbs(), 3);
    }

    @Test
    void itIsOffTheGroundWithinAThousandMetresOrSoAndFoldsItsLegsAsItClimbs() {
        final Craft.Standing stands = new FromSheet(sheet).craft().standing();
        final Flight on = going(1, 0);
        final Flight still = on.set(new Moves(new Spot(0, stands.high(), 0), stands.turned()), on.supply(), 9.81, on
                .round());
        onboard = new Onboard(still);
        Flight now = flown(still, new Moved(1, 0, 0, 1), List.of(), 15);
        while (new Readings(now).rolling() && now.nought().along() < 2_000) {
            now = flown(now, new Moved(1, 0, 0, 1), List.of(), 0.5);
        }
        assertEquals(1_000, now.nought().along(), 200);
        assertEquals(1, now.controls().legs());
        now = flown(now, new Moved(1, 0, 0, 1), List.of(), 22);
        assertEquals(0, now.controls().legs());
        assertTrue(now.nought().up() > 80, "at " + now.nought().up());
    }

    /** As heavy as it may be, from a runway of 3,800 m and back to it. */
    @Test
    void itFliesAWholeFlightByItselfAndIsSetDownSoftlyAndStoppedInTime() {
        final Flight ready = ready(sheet.laden());
        final Airstrip.Way back = way(false);
        final Flight up = until(ready, now -> !new Readings(now).rolling() && now.nought().along() > 200, 60);
        assertEquals(2_000, new Readings(up).at().along(), 300);
        final Flight low = until(up, now -> phase() == Phase.FLARES, 600);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        final Flight rolls = until(low, now -> new Readings(now).speed() < 45, 60);
        assertEquals(1, rolls.controls().spoils());
        assertTrue(rolls.spins().getFirst().lifts() < -20_000, "its engines push it back");
        final Readings stood = new Readings(until(rolls, now -> phase() == Phase.STANDS, 60));
        assertEquals(0, back.beside(stood.at()), 1);
        assertTrue(back.beyond(stood.at()) > 800 && back.beyond(stood.at()) < 1_800, () -> "stopped at " + stood.at());
    }

    /** Its way back is too short for it to climb so high and come down again. */
    @Test
    void sentHigherThanItsWayIsLongForItCirclesUpAndDownAgain() {
        final Flight stands = ready(sheet, 1_500);
        final Flight high = until(stands, now -> now.nought().up() > 1_495, 300);
        assertTrue(high.nought().up() > 1_495, () -> "it came to " + high.nought().up());
        final Readings stood = new Readings(until(high, now -> phase() == Phase.STANDS, 600));
        assertEquals(Phase.STANDS, phase());
        assertEquals(0, way(false).beside(stood.at()), 3);
        assertTrue(way(false).beyond(stood.at()) < 1_800, () -> "stopped at " + stood.at());
    }

    /** One of two failed just as it is off the ground, as heavy as it may be. */
    @Test
    void anEngineFailingAsItLiftsOffItClimbsOnAndComesBackAndLands() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                60);
        failed = List.of(0);
        final Flight on = until(up, now -> phase() == Phase.GOES, 240);
        assertEquals(Phase.GOES, phase());
        assertTrue(new Readings(on).at().along() < 12_000, () -> "at " + on.nought());
        assertEquals(0, on.nought().across(), 30, "straight on");
        final Flight low = until(on, now -> phase() == Phase.FLARES, 900);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        final Readings stood = new Readings(until(low, now -> phase() == Phase.STANDS, 90));
        assertEquals(Phase.STANDS, phase());
        assertEquals(0, way(false).beside(stood.at()), 5);
        assertTrue(way(false).beyond(stood.at()) < 2_400, () -> "stopped at " + stood.at());
    }

    @Test
    void anEngineFailingAsItRunsItStopsOnTheRunway() {
        final Flight runs = until(ready(sheet.laden()), now -> new Readings(now).speed() > 60, 60);
        failed = List.of(1);
        final Flight stood = until(runs, now -> phase() == Phase.STANDS, 60);
        assertEquals(Phase.STANDS, phase());
        assertTrue(stood.nought().along() < 3_000 && Math.abs(stood.nought().across()) < 10, () -> "at " + stood
                .nought());
    }

    /** Held back all the way with nothing pushing it, high up. */
    @Test
    void pulledUpHardWithItsPowerOffItIsKeptFromStalling() {
        Flight now = going(110, 0);
        onboard = new Onboard(now);
        for (int k = 0; k < 40; k++) {
            now = flown(now, new Moved(1, 0, 0, -1), List.of(), 1);
            assertTrue(now.nears() < 1 && Math.abs(new Readings(now).bank()) < 0.2, "after " + k + " s: " +
                    now.nears());
        }
    }

    /** It has burnt six tonnes: in place of 65 it weighs 59. */
    @Test
    void whatItHasBurntMakesItLighterAndSlowerToComeIn() {
        final Flight full = going(110, 0);
        final Jets jets = (Jets) full.supply();
        final Flight light = full.fed(new Jets(jets.by(), jets.still(), jets.works(), jets.hot(), jets.fuel() - 6_000,
                jets.gives(), jets.burns()));
        assertEquals(59_000, light.craft().mass(), 1);
        final double lands = new Figures(full).speeds().lands();
        assertEquals(lands * Math.sqrt(59 / 65.0), new Figures(light).speeds().lands(), 0.1);
        assertEquals(light.craft().mass(), flown(light, new Moved(), List.of(), 10).craft().mass() + jets.by().fuel()
                - 6_000 - ((Jets) flown(light, new Moved(), List.of(), 10).supply()).fuel(), 2);
    }

    @Test
    void setToBrakeItselfItSlowsAsMuchAsThatFromTouchingDownTillItStands() {
        final Flight on = going(95, 0);
        final Flight high = on.set(new Moves(new Spot(0, 60, 0), new Turn(), new Spot(0, 0, 95), new Spot(0, 0, 0)), on
                .supply(), 9.81, on.round());
        onboard = new Onboard(high);
        set = new Levered(OptionalDouble.of(1), OptionalDouble.of(1), OptionalDouble.empty(), OptionalDouble.of(2.8));
        Flight now = flown(high, new Moved(), List.of(), 27);
        for (int k = 0; k < 600 && !new Readings(now).rolling(); k++) {
            now = flown(now, new Moved(-1, 0, 0, -1), List.of(), 0.1);
        }
        final Flight soon = flown(now, new Moved(), List.of(), 7);
        final Flight later = flown(soon, new Moved(), List.of(), 5);
        assertEquals(2.8, (new Readings(soon).over() - new Readings(later).over()) / 5, 0.25);
        assertEquals(0, new Readings(flown(later, new Moved(), List.of(), 25)).over(), 0.2);
    }

    /** Standing at the end of a runway of 3,800 m, sent round and back to it. */
    private Flight ready(final Sheet of) {
        return ready(of, 450);
    }

    private Flight ready(final Sheet of, final double high) {
        final Craft.Standing stands = new FromSheet(of).craft().standing();
        final Flight begun = going(of, 1, 0);
        final Flight still = begun.set(new Moves(new Spot(0, stands.high(), 15), stands.turned()), begun.supply(), 9.81,
                begun.round());
        onboard = new Onboard(still);
        final Flight ready = flown(still, new Moved(), List.of(), 1);
        onboard = onboard.sent(new Route(way(true), way(false), high, 110), new Readings(ready));
        return ready;
    }

    private Airstrip.Way way(final boolean along) {
        final Airstrip.Use use = new Airstrip.Use(Math.toRadians(3), true, true);
        return new Airstrip("Main", new Spot(0, 0, 0), new Spot(0, 0, 3_800), 60, use, use).way(along);
    }

    private Phase phase() {
        return onboard.journey().orElseThrow().phase();
    }

    /** Flown by itself till it is so, or that long. */
    private Flight until(final Flight from, final Predicate<Flight> so, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE && !so.test(now); k++) {
            onboard = onboard.stepped(By.WHOLE, new Moved(), new Readings(now), 1.0 / RATE);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(true, failed), onboard
                    .controls())).state();
        }
        return now;
    }

    @Test
    void itsFlapsDownItComesDownAsAskedItsStickStandingEasyAndIsSetDownSoftly() {
        final Flight high = going(85, 0);
        final Flight comes = high.set(new Moves(new Spot(0, 300, 0), new Turn(), new Spot(0, 0, 85), new Spot(0, 0, 0)),
                high.supply(), 9.81, high.round());
        onboard = new Onboard(comes);
        final Flight down = flown(flown(comes, new Moved(0, 0, 0, -1), List.of(), 15), new Moved(-1, 0, 0, -1), List
                .of(), 13);
        assertEquals(1, down.controls().flaps(), 0.01);
        assertEquals(1, down.controls().legs());
        assertEquals(-10, new Readings(down).climbs(), 1.5);
        assertTrue(Math.abs(down.controls().pitch()) < 0.6, "held at " + down.controls().pitch());
        Flight now = down;
        double sinks = 0;
        for (int k = 0; k < 600 && !new Readings(now).rolling(); k++) {
            sinks = new Readings(now).climbs();
            now = flown(now, new Moved(-1, 0, 0, -1), List.of(), 0.1);
        }
        assertTrue(new Readings(now).rolling());
        assertTrue(sinks > -1.5, "at " + sinks);
    }
}
