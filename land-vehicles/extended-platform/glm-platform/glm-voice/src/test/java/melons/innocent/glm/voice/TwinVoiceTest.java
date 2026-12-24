package melons.innocent.glm.voice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * The motorcycle's twin heard with no speakers: what it is made of at steady revs, against a twin fired evenly; the
 * same samples however its steps are grouped and however often it is run; no click while it is driven roughly; within
 * full scale, idling quieter than pulling; and a step of it cheap.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TwinVoiceTest {

    private static final int RATE = 48_000;
    private static final double REVS = 2_557;
    /** The most two neighbouring samples may differ by, anywhere, however roughly it is driven. */
    private static final double NEIGHBOURS = 0.4;

    private final PistonSpec twin = new TwinVoice().spec();
    private final Sweeps sweeps = new Sweeps();

    @Test
    void theTwinsBeatIsUnevenAndAnEvenTwinsIsNot() {
        final Spectrum uneven = steady(twin);
        final double cycle = twin.cycles(REVS);
        final int top = uneven.strongest(15, 2_000);
        final double over = uneven.hertz(top) / cycle;
        final double top1 = uneven.decibels(top);
        System.out.println(String.format(Locale.ROOT, "the twin at %.0f rpm: its cycle %.2f Hz, its firing %.2f Hz;"
                + " strongest at %.2f Hz, %.2f times the cycle, %.1f dB; the firing %.1f dB, the half rate %.1f dB",
                REVS, cycle, 2 * cycle, uneven.hertz(top), over, top1, uneven.near(2 * cycle), uneven.near(cycle)));
        assertEquals(Math.round(over), over, 0.03, "its strongest line is on its cycle's own series");
        assertTrue(Math.round(over) >= 1 && Math.round(over) <= 8, "and low in it: " + over);
        assertTrue(uneven.near(2 * cycle) > top1 - 12, "its firing rate is strong in it");
        assertTrue(uneven.near(cycle) > top1 - 20, "the half rate of its uneven beat is there");
        final PistonSpec even = twin.with(List.of(new Cylinder(0, twin.cylinders().get(1).pipe(), 1),
                new Cylinder(360, twin.cylinders().get(1).pipe(), 1)));
        final Spectrum evenly = steady(even);
        final int its = evenly.strongest(15, 2_000);
        final double evenOver = evenly.hertz(its) / (2 * cycle);
        System.out.println(String.format(Locale.ROOT, "fired evenly: strongest at %.2f Hz, %.2f times the firing, %.1f"
                + " dB; the half rate %.1f dB", evenly.hertz(its), evenOver, evenly.decibels(its),
                evenly.near(cycle)));
        assertEquals(Math.round(evenOver), evenOver, 0.03, "an even twin's strongest line is on its firing's series");
        assertTrue(evenly.near(cycle) < evenly.decibels(its) - 40, "and it has no half rate");
    }

    @Test
    void stepByStepGivesTheSameSamplesAsInAnotherGrouping() {
        final List<EngineFacts> facts = sweeps.rough(twin.idle(), twin.limit());
        final double[] whole = new Rendering().rendered(new PistonVoice(twin, 5), facts);
        final double[] grouped = new double[whole.length];
        PistonState kept = new PistonVoice(twin, 5).rest();
        EngineFacts was = facts.getFirst();
        for (int from = 0; from < facts.size(); from += 7) {
            // a voice made afresh each group, taking up the state kept from the last
            final Playing<EngineFacts, PistonState> playing = new Playing<>(new PistonVoice(twin, 5), kept, was);
            for (int s = from; s < Math.min(facts.size(), from + 7); s++) {
                playing.next(facts.get(s), new Tick(s, 120)).copied(grouped, s * 400);
            }
            kept = playing.state();
            was = playing.was();
        }
        assertArrayEquals(whole, grouped, "sample for sample, bit for bit");
    }

    @Test
    void theSameRunTwiceGivesTheSameSamplesItsPopsIncluded() {
        final List<EngineFacts> facts = sweeps.rough(twin.idle(), twin.limit());
        final double[] first = new Rendering().rendered(new PistonVoice(twin, 11), facts);
        final double[] second = new Rendering().rendered(new PistonVoice(twin, 11), facts);
        assertArrayEquals(first, second);
        final double[] other = new Rendering().rendered(new PistonVoice(twin, 12), facts);
        assertTrue(!java.util.Arrays.equals(first, other), "another seed is another run of chances");
    }

    @Test
    void noTwoNeighbouringSamplesDifferByMoreThanTheBoundWhileItIsDrivenRoughly() {
        final double[] s = new Rendering().rendered(new PistonVoice(twin, 3), sweeps.rough(twin.idle(),
                twin.limit()));
        double most = 0;
        double atEdges = 0;
        double within = 0;
        for (int i = 1; i < s.length; i++) {
            final double d = Math.abs(s[i] - s[i - 1]);
            most = Math.max(most, d);
            if (i % 400 == 0) {
                atEdges = Math.max(atEdges, d);
            } else {
                within = Math.max(within, d);
            }
        }
        System.out.println(String.format(Locale.ROOT, "neighbours differ by %.3f at most: %.3f where steps meet, %.3f"
                + " within them", most, atEdges, within));
        assertTrue(most <= NEIGHBOURS, "no click: " + most);
        assertTrue(atEdges <= within, "where two steps meet is no rougher than within one");
    }

    @Test
    void itStaysWithinFullScaleIsNotSilentAndIdlesQuieterThanItPulls() {
        final double[] s = new Rendering().rendered(new PistonVoice(twin, 9), sweeps.pulled(twin.idle(),
                twin.limit()));
        double most = 0;
        for (final double x : s) {
            most = Math.max(most, Math.abs(x));
        }
        final double idling = level(new Rendering().rendered(new PistonVoice(twin, 9),
                sweeps.steady(new EngineFacts(twin.idle()), 2)));
        final double pulling = level(new Rendering().rendered(new PistonVoice(twin, 9),
                sweeps.steady(new EngineFacts(4_000, 1, 1), 2)));
        System.out.println(String.format(Locale.ROOT, "loudest %.3f; idling %.3f, pulling hard at 4,000 %.3f",
                most, idling, pulling));
        assertTrue(most <= 1 && most > 0.1, "within full scale and heard: " + most);
        assertTrue(idling > 0.005 && idling < 0.6 * pulling, "idling quieter than pulling");
    }

    @Test
    void aStepOfTheTwinIsCheap() {
        final PistonVoice voice = new PistonVoice(twin, 1);
        final List<EngineFacts> facts = sweeps.rough(twin.idle(), twin.limit());
        final Playing<EngineFacts, PistonState> playing = new Playing<>(voice, facts.getFirst());
        long step = 0;
        for (int round = 0; round < 3; round++) {
            for (final EngineFacts f : facts) {
                playing.next(f, new Tick(step++, 120));
            }
        }
        final long began = System.nanoTime();
        final int timed = 3 * facts.size();
        for (int round = 0; round < 3; round++) {
            for (final EngineFacts f : facts) {
                playing.next(f, new Tick(step++, 120));
            }
        }
        final double each = (System.nanoTime() - began) / 1e6 / timed;
        System.out.println(String.format(Locale.ROOT, "a step of the twin's sound: %.4f ms on average, of %d", each,
                timed));
        assertTrue(each < 0.3, "a step well under a frame: " + each + " ms");
    }

    private Spectrum steady(final PistonSpec spec) {
        final double[] s = new Rendering().rendered(new PistonVoice(spec, 7), sweeps.steady(new EngineFacts(REVS,
                0.5, 0.5), 4));
        return new Fourier(131_072).spectrum(s, RATE);
    }

    private double level(final double[] s) {
        double sum = 0;
        for (int i = s.length / 4; i < s.length; i++) {
            sum += s[i] * s[i];
        }
        return Math.sqrt(sum / (s.length - s.length / 4));
    }
}
