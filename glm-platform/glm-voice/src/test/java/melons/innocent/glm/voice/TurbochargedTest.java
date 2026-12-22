package melons.innocent.glm.voice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;
import melons.innocent.sound.voices.TurboFacts;
import melons.innocent.sound.voices.TurboState;
import melons.innocent.sound.voices.TurboVoice;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Turbocharger;
import org.junit.jupiter.api.Test;

/**
 * A turbocharger's own voice with no speakers: its whistle's line rising as the boost does and nothing at all with no
 * boost; the throttle shut on boost letting it go with a hiss that rises with no click, and shut off boost with none;
 * the same samples however its steps are grouped; and a step of it cheap, beside the V6 it blows.
 */
class TurbochargedTest {

    private static final int RATE = 48_000;
    private static final int STEPS = 120;

    @Test
    void itsWhistlesLineRisesWithTheBoostAndIsNotThereWithNone() {
        final Turbocharger turbo = new Turbocharger();
        double last = 0;
        for (final double boost : new double[] {0.2, 0.5, 0.8, 1}) {
            final double[] s = new Rendering().rendered(new TurboVoice(turbo, 3), held(3_500, 1, boost, 2));
            final Spectrum heard = new Fourier(65_536).spectrum(s, RATE);
            final int line = new Peaks(heard).strongest(300, 8_000, 1).getFirst();
            System.out.println(String.format(Locale.ROOT, "at boost %.1f its whistle is at %.0f Hz (%.0f by its"
                    + " shaft), %.1f dB", boost, heard.hertz(line), turbo.note(Math.sqrt(boost)),
                    heard.decibels(line)));
            assertEquals(turbo.note(Math.sqrt(boost)), heard.hertz(line), 3, "its line is where its shaft sings");
            assertTrue(heard.hertz(line) > last, "higher with more boost");
            last = heard.hertz(line);
        }
        final double[] none = new Rendering().rendered(new TurboVoice(turbo, 3), held(3_500, 1, 0, 2));
        double most = 0;
        for (final double x : none) {
            most = Math.max(most, Math.abs(x));
        }
        System.out.println("with no boost, its loudest sample " + most);
        assertEquals(0, most, "nothing at all with no boost");
    }

    @Test
    void shutOnBoostItsValveHissesWithNoClickAndShutOffBoostItDoesNot() {
        final Turbocharger turbo = new Turbocharger();
        final double[] blown = new Rendering().rendered(new TurboVoice(turbo, 4), lifted(0.8));
        final double[] calm = new Rendering().rendered(new TurboVoice(turbo, 4), lifted(0.2));
        final int shut = STEPS * 400;
        final double hissed = level(blown, shut, shut + RATE / 4) - level(blown, shut - RATE / 4, shut);
        final double still = level(calm, shut, shut + RATE / 4);
        // the throttle, eased across the step it is shut in, passes the valve's mark three quarters through it
        final int blows = shut + 300;
        final double first = loudest(blown, blows, blows + 48);
        final double onset = jump(blown, blows, blows + 96);
        final double body = jump(blown, blows + 480, blows + 4_800);
        final double before = jump(blown, shut - RATE / 4, shut);
        final double loudest = loudest(blown, shut, shut + RATE / 4);
        System.out.println(String.format(Locale.ROOT, "shut on boost 0.8: the quarter second after %.4f louder than"
                + " the one before; its loudest %.3f, in its first millisecond %.4f; neighbours differ by %.4f at most"
                + " in its first two milliseconds, %.4f in the hiss's body, %.4f before it; shut on boost 0.2 the"
                + " quarter second after %.4f", hissed, loudest, first, onset, body, before, still));
        assertTrue(hissed > 0.02, "a hiss once the throttle is shut on boost");
        assertTrue(first < loudest / 3, "rising, with no click");
        assertTrue(onset < body, "where it begins no rougher than the hiss itself");
        assertTrue(still < hissed / 4, "no hiss shut off boost");
    }

    @Test
    void stepByStepItGivesTheSameSamplesAsInAnotherGroupingAndTwice() {
        final Turbocharger turbo = new Turbocharger();
        final List<TurboFacts> facts = new ArrayList<>(lifted(0.9));
        facts.addAll(lifted(0.5));
        final double[] whole = new Rendering().rendered(new TurboVoice(turbo, 5), facts);
        assertArrayEquals(whole, new Rendering().rendered(new TurboVoice(turbo, 5), facts));
        final double[] grouped = new double[whole.length];
        TurboState kept = new TurboVoice(turbo, 5).rest();
        TurboFacts was = facts.getFirst();
        for (int from = 0; from < facts.size(); from += 5) {
            final Playing<TurboFacts, TurboState> playing = new Playing<>(new TurboVoice(turbo, 5), kept, was);
            for (int s = from; s < Math.min(facts.size(), from + 5); s++) {
                playing.next(facts.get(s), new Tick(s, STEPS)).copied(grouped, s * 400);
            }
            kept = playing.state();
            was = playing.was();
        }
        assertArrayEquals(whole, grouped, "sample for sample, bit for bit");
    }

    @Test
    void aStepOfTheV6AndItsTurbochargerTogetherIsCheap() {
        final PistonVoice engine = new V6Voice().voice(new Turbine(0.35), 1);
        final Playing<EngineFacts, PistonState> v6 = new Playing<>(engine, new EngineFacts(800));
        final Playing<TurboFacts, TurboState> turbo = new Playing<>(new TurboVoice(new Turbocharger(), 1),
                new TurboFacts(800, 0, 0));
        final List<TurboFacts> facts = new ArrayList<>(lifted(0.9));
        facts.addAll(lifted(0.4));
        long step = 0;
        long began = 0;
        for (int round = 0; round < 4; round++) {
            if (round == 1) {
                began = System.nanoTime();
            }
            for (final TurboFacts f : facts) {
                final Tick tick = new Tick(step++, STEPS);
                v6.next(new EngineFacts(f.revs(), f.throttle(), f.throttle()), tick);
                turbo.next(f, tick);
            }
        }
        final double each = (System.nanoTime() - began) / 1e6 / (3.0 * facts.size());
        System.out.println(String.format(Locale.ROOT, "a step of the turbocharged V6 and its turbocharger: %.4f ms",
                each));
        assertTrue(each < 0.5, "a step well under a frame: " + each + " ms");
    }

    /** Held at {@code revs}, {@code throttle} and {@code boost} for {@code seconds}. */
    private List<TurboFacts> held(final double revs, final double throttle, final double boost,
                                  final double seconds) {
        return new ArrayList<>(Collections.nCopies((int) Math.round(seconds * STEPS), new TurboFacts(revs, throttle,
                boost)));
    }

    /** A second flat out on {@code boost}, then the throttle shut, the boost falling away as a drivetrain's does. */
    private List<TurboFacts> lifted(final double boost) {
        final List<TurboFacts> out = held(4_500, 1, boost, 1);
        double left = boost;
        for (int s = 0; s < STEPS; s++) {
            left *= Math.exp(-1.0 / (0.45 * STEPS));
            out.add(new TurboFacts(4_000, 0, left));
        }
        return out;
    }

    private double level(final double[] s, final int from, final int to) {
        double sum = 0;
        for (int i = from; i < to; i++) {
            sum += s[i] * s[i];
        }
        return Math.sqrt(sum / (to - from));
    }

    private double jump(final double[] s, final int from, final int to) {
        double most = 0;
        for (int i = from + 1; i < to; i++) {
            most = Math.max(most, Math.abs(s[i] - s[i - 1]));
        }
        return most;
    }

    private double loudest(final double[] s, final int from, final int to) {
        double most = 0;
        for (int i = from; i < to; i++) {
            most = Math.max(most, Math.abs(s[i]));
        }
        return most;
    }
}
