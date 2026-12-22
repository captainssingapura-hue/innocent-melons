package melons.innocent.glm.voice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import melons.innocent.core.tick.Tick;
import melons.innocent.glm.engine.Firing;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.Turbine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * The GLM V6 heard with no speakers: fired as its crank and cam fire it, its strongest lines where that firing puts
 * them; the same samples however its steps are grouped and however often it is run; quieter and duller through a
 * turbine than with none at the same facts; within full scale; and a step of it cheap.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class V6VoiceTest {

    private static final int RATE = 48_000;
    private static final double REVS = 3_000;

    private final V6Voice v6 = new V6Voice();
    private final PistonSpec free = v6.spec();
    private final Sweeps sweeps = new Sweeps();

    @Test
    void itFiresEvenlyEveryHundredAndTwentyDegreesItsBanksTakingTurns() {
        final Firing firing = v6.firing();
        final List<Integer> banks = firing.order().stream().map(firing::bank).toList();
        System.out.println("the V6 fires " + firing.written() + ", banks " + banks + ", gaps " + firing.gaps()
                + (firing.even() ? ", evenly" : ", unevenly"));
        assertTrue(firing.even(), "its split pins fire it evenly");
        assertEquals(List.of(0, 1, 0, 1, 0, 1), banks, "its banks take turns");
    }

    @Test
    void atThreeThousandItsStrongestLinesAreOnItsFiringsSeriesAndItsBanksHalfRateIsThereBeneath() {
        final Spectrum heard = steady(free);
        final double cycle = free.cycles(REVS);
        final double fires = free.firing(REVS);
        final List<Integer> peaks = new Peaks(heard).strongest(15, 2_500, 8);
        final StringBuilder said = new StringBuilder(String.format(Locale.ROOT, "the V6 at %.0f rpm: its cycle %.1f"
                + " Hz, a bank's firing %.1f Hz, its firing %.1f Hz; its strongest lines:", REVS, cycle, fires / 2,
                fires));
        for (final int k : peaks) {
            said.append(String.format(Locale.ROOT, "%n  %.1f Hz, %.2f times the cycle, %.1f dB", heard.hertz(k),
                    heard.hertz(k) / cycle, heard.decibels(k)));
        }
        System.out.println(said);
        final double top = heard.decibels(peaks.getFirst());
        final double over = heard.hertz(peaks.getFirst()) / fires;
        assertEquals(Math.round(over), over, 0.03, "its strongest line is on its firing's series");
        assertTrue(heard.near(fires) > top - 12, "its firing rate is strong in it");
        assertTrue(heard.near(fires / 2) < top - 6 && heard.near(fires / 2) > top - 45,
                "a bank's own rate is there, beneath it, the two banks' pipes not alike");
    }

    @Test
    void theSameRunGivesTheSameSamplesTwiceAndInAnotherGroupingTurbochargedOrNot() {
        for (final PistonSpec spec : List.of(free, v6.turbocharged(new Turbine(0.35)))) {
            final List<EngineFacts> facts = sweeps.rough(spec.idle(), spec.limit());
            final double[] whole = new Rendering().rendered(new PistonVoice(spec, 5), facts);
            assertArrayEquals(whole, new Rendering().rendered(new PistonVoice(spec, 5), facts), spec.name());
            final double[] grouped = new double[whole.length];
            PistonState kept = new PistonVoice(spec, 5).rest();
            EngineFacts was = facts.getFirst();
            for (int from = 0; from < facts.size(); from += 7) {
                final Playing<EngineFacts, PistonState> playing = new Playing<>(new PistonVoice(spec, 5), kept, was);
                for (int s = from; s < Math.min(facts.size(), from + 7); s++) {
                    playing.next(facts.get(s), new Tick(s, 120)).copied(grouped, s * 400);
                }
                kept = playing.state();
                was = playing.was();
            }
            assertArrayEquals(whole, grouped, spec.name() + ", sample for sample, bit for bit");
        }
    }

    /**
     * What leaves the tail, told apart from the thump and the intake by hearing the engine again with its exhaust all
     * but taken away, the same chances drawn, and taking the one from the other: at half throttle, where its soft
     * limit hardly bends, so what is heard is as near as can be the sum of its parts.
     */
    @Test
    void throughItsTurbineItsExhaustIsQuieterAndDullerThanWithNoneAtTheSameFacts() {
        final List<EngineFacts> facts = sweeps.steady(new EngineFacts(REVS, 0.5, 0.5), 3);
        final double[] gone = new Rendering().rendered(new PistonVoice(v6.turbocharged(new Turbine(0.999_999, 1)), 2),
                facts);
        final double[] whole = new Rendering().rendered(new PistonVoice(v6.turbocharged(new Turbine()), 2), facts);
        final double[] blownWhole = new Rendering().rendered(new PistonVoice(v6.turbocharged(new Turbine(0.35)), 2),
                facts);
        final Colour open = new Colour(apart(whole, gone));
        final Colour blunted = new Colour(apart(blownWhole, gone));
        final Colour all = new Colour(whole);
        final Colour allBlown = new Colour(blownWhole);
        System.out.println(String.format(Locale.ROOT, "at %.0f rpm, half throttle, what leaves the tail: with no"
                + " turbine level %.4f, centre %.0f Hz, %.1f%% over 1 kHz; through the turbine level %.4f (%.1f dB),"
                + " centre %.0f Hz, %.1f%% over 1 kHz; the whole engine %.4f and through the turbine %.4f (%.1f dB),"
                + " its centre %.0f and %.0f Hz", REVS, open.level(), open.centre(), 100 * open.over(1_000),
                blunted.level(), 20 * Math.log10(blunted.level() / open.level()), blunted.centre(),
                100 * blunted.over(1_000), all.level(), allBlown.level(), 20 * Math.log10(allBlown.level()
                / all.level()), all.centre(), allBlown.centre()));
        assertTrue(blunted.level() < 0.7 * open.level(), "its exhaust quieter through the turbine");
        assertTrue(blunted.centre() < 0.8 * open.centre(), "and duller");
        assertTrue(blunted.over(1_000) < 0.5 * open.over(1_000), "much less of it over a kilohertz");
        assertTrue(allBlown.centre() < all.centre(), "and the whole engine duller for it");
    }

    private double[] apart(final double[] heard, final double[] without) {
        final double[] out = new double[heard.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = heard[i] - without[i];
        }
        return out;
    }

    @Test
    void pulledAndDrivenRoughlyItStaysWithinFullScaleWithNoNaNTurbochargedOrNot() {
        for (final PistonSpec spec : List.of(free, v6.turbocharged(new Turbine(0.35)))) {
            final List<EngineFacts> facts = new ArrayList<>(sweeps.pulled(spec.idle(), spec.limit()));
            facts.addAll(sweeps.rough(spec.idle(), spec.limit()));
            final double[] s = new Rendering().rendered(new PistonVoice(spec, 9), facts);
            double most = 0;
            for (final double x : s) {
                assertTrue(Double.isFinite(x), spec.name() + ": a number");
                most = Math.max(most, Math.abs(x));
            }
            System.out.println(String.format(Locale.ROOT, "%s pulled and driven roughly: loudest %.3f", spec.name(),
                    most));
            assertTrue(most <= 1 && most > 0.05, spec.name() + ": within full scale and heard: " + most);
        }
    }

    @Test
    void aStepOfTheV6IsCheap() {
        for (final PistonSpec spec : List.of(free, v6.turbocharged(new Turbine(0.35)))) {
            final Playing<EngineFacts, PistonState> playing = new Playing<>(new PistonVoice(spec, 1), new EngineFacts(
                    spec.idle()));
            final List<EngineFacts> facts = sweeps.rough(spec.idle(), spec.limit());
            long step = 0;
            for (final EngineFacts f : facts) {
                playing.next(f, new Tick(step++, 120));
            }
            final long began = System.nanoTime();
            for (int round = 0; round < 3; round++) {
                for (final EngineFacts f : facts) {
                    playing.next(f, new Tick(step++, 120));
                }
            }
            final double each = (System.nanoTime() - began) / 1e6 / (3.0 * facts.size());
            System.out.println(String.format(Locale.ROOT, "a step of %s: %.4f ms on average", spec.name(), each));
            assertTrue(each < 0.5, "a step well under a frame: " + each + " ms");
        }
    }

    private Spectrum steady(final PistonSpec spec) {
        final double[] s = new Rendering().rendered(new PistonVoice(spec, 7), sweeps.steady(new EngineFacts(REVS,
                0.5, 0.5), 4));
        return new Fourier(131_072).spectrum(s, RATE);
    }
}
