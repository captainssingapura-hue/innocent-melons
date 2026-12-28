package melons.innocent.frame.running;

import melons.innocent.core.tick.Tick;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The heavy pickup's V8: as strong as it is said to be, as quick as one was timed, and heard as it turns. */
class HeavyRunningTest {

    private static final double STEP = 1.0 / 120;
    private static final int RATE = 48_000;
    private static final double WHEEL = 0.39;
    private static final Road ROAD = new Road(3_040, 1.7, 360, 13_000);

    /** One with {@code axles}, its wheels rolling {@code wheel} round, driven by what it comes with. */
    private Works works(final HeavyAxles axles, final double wheel) {
        return new Works(new HeavyHaul(axles, wheel).hauler().empty(), new PickupAlone(PickupEngine.TRUCK_V8).unit()
                .powertrain());
    }

    @Test
    void asStrongAsItsMakerSays() {
        final Works works = works(HeavyAxles.STANDARD, WHEEL);
        final double horses = works.through().motor().pulling().pull(5_500) * 5_500 * 2 * Math.PI / 60 / 745.7;
        assertEquals(430, horses, 1);
        assertEquals(485 * 1.3558, works.through().motor().pulling().most(), 1);
        assertEquals(53.5, new HeavyHaul(HeavyAxles.PULLING, WHEEL).hauler().empty().behind(Gearboxes.HEAVY_TEN_SPEED,
                Axles.LOW, 0, 0).last() * Gearboxes.HEAVY_TEN_SPEED.gears().ladder().ratio(1), 0.5, "all told");
    }

    /**
     * One with the shorter axles on 35 inch tyres, 3,116 kg and a driver, was timed at 7.3 s to 60 miles an hour:
     * driven by all four wheels, as such a test is run, and timed from its first foot on, some 0.3 s after it starts.
     */
    @Test
    void asQuickAsOneWasTimed() {
        final double took = flatOut(works(HeavyAxles.PULLING, 0.43), new Road(3_200, 1.9, 380,
                25_000), 96.6);
        assertEquals(7.6, took, 0.7);
    }

    @Test
    void upThroughItsGears() {
        for (final HeavyAxles axles : HeavyAxles.values()) {
            final double took = flatOut(works(axles, WHEEL), ROAD, 100);
            assertTrue(took > 6 && took < 10, axles + " to 100 km/h in " + took);
        }
    }

    /** Along the flat at 100 km/h with the pedal hardly down it is in top, or nearly, its engine turning slowly. */
    @Test
    void easyOnTheMotorway() {
        final Works works = works(HeavyAxles.STANDARD, WHEEL);
        Moment now = started(works, ROAD);
        for (int k = 0; k < 120 / STEP; k++) {
            now = works.stepped(now, driver(Math.clamp(0.15 + 0.08 * (100 - now.going().kmh()), 0, 0.6)), ROAD, STEP);
        }
        assertEquals(100, now.going().kmh(), 2);
        assertTrue(now.going().box().gear() >= 9 && now.going().engine().revs() < 2_000, now.going().toString());
        System.out.printf(Locale.ROOT, "at %.0f km/h in %d, %.0f a minute%n", now.going().kmh(),
                now.going().box().gear(), now.going().engine().revs());
    }

    @Test
    void heardAsItTurnsLowerThanTheLightOnes() {
        final PistonSpec spec = new HeavyVoice().spec();
        final PistonSpec light = new PickupVoice(PickupEngine.V8).spec();
        for (final double revs : new double[] {spec.idle(), 2_000, 4_000}) {
            final double open = revs < 1_000 ? 0.1 : 1;
            final double[] heard = heard(spec, new EngineFacts(revs, open, open));
            final double[] other = heard(light, new EngineFacts(revs, open, open));
            System.out.printf(Locale.ROOT, "%.0f a minute: level %.3f, the light V8's %.3f; middle %.0f Hz, %.0f%n",
                    revs, level(heard), level(other), middle(heard), middle(other));
            assertTrue(revs > 2_000 || middle(heard) < middle(other), "lower at " + revs);
            assertEquals(1, level(heard) / level(other), 0.35, "about as loud at " + revs);
            for (final double s : heard) {
                assertTrue(Math.abs(s) <= 1, "within full scale");
            }
        }
        final double[] pulling = heard(spec, new EngineFacts(4_000, 1, 1));
        final double cycle = spec.cycles(4_000);
        assertTrue(strength(pulling, spec.firing(4_000)) > 5 * strength(pulling, spec.firing(4_000) + cycle * 0.5));
        assertTrue(level(heard(spec, new EngineFacts(0, 0, 0))) < 0.001, "silent stopped");
    }

    /** Flat out from a stand, each gear in its turn, never past its limit: how long to {@code kmh}. */
    private double flatOut(final Works works, final Road road, final double kmh) {
        Moment now = started(works, road);
        final StringBuilder said = new StringBuilder("last " + works.vehicle().last(works.through().box()));
        double took = 0;
        int gear = 1;
        for (int k = 0; k < 40 / STEP; k++) {
            now = works.stepped(now, driver(1), road, STEP);
            if (now.going().box().next() != gear) {
                assertEquals(gear + 1, now.going().box().next(), "one gear at a time");
                gear = now.going().box().next();
                said.append(String.format(Locale.ROOT, "; %d at %.0f km/h, %.0f", gear, now.going().kmh(),
                        now.going().engine().revs()));
            }
            took = now.going().kmh() < kmh ? k * STEP : took;
            assertTrue(now.going().engine().revs() < works.through().motor().limit() + 100, "held at its limit");
        }
        System.out.printf(Locale.ROOT, "%s; to %.0f km/h in %.1f s%n", said, kmh, took);
        return took;
    }

    private Moment started(final Works works, final Road road) {
        Moment now = new Moment();
        for (int k = 0; k < 3 / STEP; k++) {
            now = works.stepped(now, new Driver(true, 0, 1, k * STEP < 2 ? Lever.P : Lever.D, 0, Axles.REAR), road,
                    STEP);
        }
        assertEquals(works.through().motor().idle(), now.going().engine().revs(), 40, "idling in gear");
        return now;
    }

    private Driver driver(final double throttle) {
        return new Driver(true, throttle, 0, Lever.D, 0, Axles.REAR);
    }

    /** Two seconds of it, the first left out. */
    private double[] heard(final PistonSpec spec, final EngineFacts facts) {
        final Playing<EngineFacts, PistonState> playing = new Playing<>(new PistonVoice(spec, 3), facts);
        final double[] all = new double[2 * RATE];
        for (int k = 0; k < 240; k++) {
            playing.next(facts, new Tick(k, 120)).copied(all, k * RATE / 120);
        }
        return Arrays.copyOfRange(all, RATE, 2 * RATE);
    }

    private double level(final double[] heard) {
        double all = 0;
        for (final double s : heard) {
            all += s * s;
        }
        return Math.sqrt(all / heard.length);
    }

    /** The middle of what is heard up to 2,000 Hz: each note counted as strongly as it sounds. */
    private double middle(final double[] heard) {
        double all = 0;
        double by = 0;
        for (int hertz = 10; hertz < 2_000; hertz += 5) {
            final double strong = strength(heard, hertz);
            all += strong * strong;
            by += strong * strong * hertz;
        }
        return by / all;
    }

    private double strength(final double[] heard, final double hertz) {
        double along = 0;
        double across = 0;
        for (int k = 0; k < heard.length; k++) {
            along += heard[k] * Math.cos(2 * Math.PI * hertz * k / RATE);
            across += heard[k] * Math.sin(2 * Math.PI * hertz * k / RATE);
        }
        return Math.hypot(along, across) / heard.length;
    }
}
