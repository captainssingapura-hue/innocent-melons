package melons.innocent.demos.roads.ride;

import java.util.List;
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

/** Flights of one airliner, by hand and by itself, for tests of it. */
abstract class AirlinerFlights {

    static final int RATE = 120;
    static final double SEA = 1_500;
    static final double HIGH = 11_000;
    final Aircraft craft;
    final Sheet sheet;
    Onboard onboard;
    Levered set = new Levered();
    List<Integer> failed = List.of();

    AirlinerFlights(final String word) {
        craft = (Aircraft) new CarAsked().offRoad(word);
        sheet = craft.sheet();
    }

    /** Flying level, so fast, that high over the sea and well clear of the ground. */
    Flight going(final double fast, final double sea) {
        return going(sheet, fast, sea);
    }

    Flight going(final Sheet of, final double fast, final double sea) {
        final Craft flies = new FromSheet(of).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6), new
                Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 9_000, "land"::equals, one -> new Hold(1, 0.1, 0.8,
                0.1, 0.012, 0));
        final Flight now = new Flight(flies, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, SEA,
                0), new Turn(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new Supply.Full(((Carried.OnWings) of
                        .carried()).fed()).supply(), 9.81, round).in(round, new Air(new Weather().thick(sea), new
                                Spot(0, 0, 0)));
        onboard = new Onboard(now);
        return now;
    }

    Flight flown(final Flight from, final Moved moved, final List<Integer> failed, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE; k++) {
            onboard = onboard.stepped(By.HELPED, moved, new Readings(now), 1.0 / RATE, set);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(true, failed),
                    onboard.controls())) .state();
        }
        return now;
    }

    double pulls(final Flight now) {
        return ((Jets) now.supply()).pulls() / 1_000;
    }

    /** Flown by itself till it is so, or that long. */
    Flight until(final Flight from, final Predicate<Flight> so, final double seconds) {
        Flight now = from;
        for (int k = 0; k < seconds * RATE && !so.test(now); k++) {
            onboard = onboard.stepped(By.WHOLE, new Moved(), new Readings(now), 1.0 / RATE);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(true, failed), onboard
                    .controls())).state();
        }
        return now;
    }

    /** Standing at the end of a runway of 3,800 m, sent round and back to it. */
    Flight ready(final Sheet of) {
        return ready(of, 450);
    }

    Flight ready(final Sheet of, final double high) {
        final Craft.Standing stands = new FromSheet(of).craft().standing();
        final Flight begun = going(of, 1, 0);
        final Flight still = begun.set(new Moves(new Spot(0, stands.high(), 15), stands.turned()), begun.supply(), 9.81,
                begun.round());
        onboard = new Onboard(still);
        final Flight ready = flown(still, new Moved(), List.of(), 1);
        onboard = onboard.sent(new Route(way(true), way(false), high, Math.max(110, new Figures(still).near())), new
                Readings(ready));
        return ready;
    }

    Phase phase() {
        return onboard.journey().orElseThrow().phase();
    }

    Airstrip.Way way(final boolean along) {
        final Airstrip.Use use = new Airstrip.Use(Math.toRadians(3), true, true);
        return new Airstrip("Main", new Spot(0, 0, 0), new Spot(0, 0, 3_800), 60, use, use).way(along);
    }
}
