package melons.innocent.frame.running;

import melons.innocent.core.tick.Tick;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Moment;
import melons.innocent.extended.running.Road;
import melons.innocent.extended.running.Works;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pickup's two engines: as strong as they are said to be, through its gears, and heard as they turn. */
class PickupRunningTest {

    private static final double STEP = 1.0 / 120;
    private static final int RATE = 48_000;
    private static final Road ROAD = new Road(2_230, 1.35, 262, 9_000);

    @ParameterizedTest
    @EnumSource(value = PickupEngine.class, names = {"V6", "V8"})
    void asStrongAsItsMakerSays(final PickupEngine engine) {
        final Works works = new Works(new PickupHaul(engine.size(), 0.436).hauler().empty(),
                new PickupAlone(engine).unit().powertrain());
        final double revs = engine == PickupEngine.V6 ? 5_000 : 6_000;
        final double horses = works.through().motor().pulling().pull(revs) * revs * 2 * Math.PI / 60 / 745.7;
        assertEquals(engine == PickupEngine.V6 ? 325 : 400, horses, 2);
        assertEquals(engine == PickupEngine.V6 ? 542 : 556, works.through().motor().pulling().most(), 0.5);
    }

    /** Flat out from a stand: quick for a pickup and no quicker, each gear in its turn, and never past its limit. */
    @ParameterizedTest
    @EnumSource(value = PickupEngine.class, names = {"V6", "V8"})
    void upThroughItsGears(final PickupEngine engine) {
        final Works works = new Works(new PickupHaul(engine.size(), 0.436).hauler().empty(),
                new PickupAlone(engine).unit().powertrain());
        Moment now = started(works);
        final StringBuilder said = new StringBuilder(engine.title());
        double hundred = 0;
        int gear = 1;
        for (int k = 0; k < 40 / STEP; k++) {
            now = works.stepped(now, driver(1), ROAD, STEP);
            if (now.going().box().next() != gear) {
                assertEquals(gear + 1, now.going().box().next(), "one gear at a time");
                gear = now.going().box().next();
                said.append(String.format(Locale.ROOT, "; %d at %.0f km/h, %.0f", gear, now.going().kmh(),
                        now.going().engine().revs()));
            }
            hundred = now.going().kmh() < 100 ? k * STEP : hundred;
            assertTrue(now.going().engine().revs() < works.through().motor().limit() + 100, "held at its limit");
        }
        System.out.printf(Locale.ROOT, "%s; to 100 km/h in %.1f s%n", said, hundred);
        assertTrue(hundred > 5 && hundred < 10, "to 100 km/h in " + hundred);
    }

    /** Its firing is where its revs put it: the strongest low line on a multiple of its cycle, louder worked harder. */
    @ParameterizedTest
    @EnumSource(value = PickupEngine.class, names = {"V6", "V8"})
    void heardAsItTurns(final PickupEngine engine) {
        final PistonSpec spec = new PickupVoice(engine).spec();
        final double[] idling = heard(spec, new EngineFacts(spec.idle(), 0.1, 0.1));
        final double[] pulling = heard(spec, new EngineFacts(4_000, 1, 1));
        assertTrue(level(pulling) > 1.5 * level(idling), level(idling) + " idling, " + level(pulling) + " pulling");
        assertTrue(level(heard(spec, new EngineFacts(0, 0, 0))) < 0.01 * level(idling), "silent stopped");
        final double cycle = spec.cycles(4_000);
        final double fires = strength(pulling, spec.firing(4_000));
        assertTrue(fires > 5 * strength(pulling, spec.firing(4_000) + cycle * 0.5), "on its firing, not beside it");
        for (final double s : pulling) {
            assertTrue(Math.abs(s) <= 1, "within full scale");
        }
        System.out.printf(Locale.ROOT, "%s: level %.3f idling, %.3f pulling at 4,000; its firing %.0f Hz, %d gaps %s%n",
                spec.name(), level(idling), level(pulling), spec.firing(4_000), spec.cylinders().size(),
                spec.cylinders().stream().map(c -> c.fires()).toList());
    }

    private Moment started(final Works works) {
        Moment now = new Moment();
        for (int k = 0; k < 3 / STEP; k++) {
            now = works.stepped(now, new Driver(true, 0, 1, k * STEP < 2 ? Lever.P : Lever.D, 0, Axles.REAR), ROAD,
                    STEP);
        }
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
