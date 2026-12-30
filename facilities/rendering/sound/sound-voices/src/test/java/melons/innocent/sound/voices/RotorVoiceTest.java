package melons.innocent.sound.voices;

import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A rotor heard: its blades going by, the air off them and its motor. */
class RotorVoiceTest {

    private static final int RATE = 48_000;

    private final RotorVoice voice = new RotorVoice(new RotorSpec(1.2, 3, 0.36), 1);

    /** The second of two seconds of it, told {@code facts} all along. */
    private double[] heard(final RotorFacts facts) {
        return Arrays.copyOfRange(new Rendering().rendered(voice, Collections.nCopies(240, facts)), RATE, 2 * RATE);
    }

    private double level(final RotorFacts facts) {
        return new Block(heard(facts)).level();
    }

    @Test
    void itsBeatIsItsBladesGoingBy() {
        for (final double revs : new double[] {600, 1_000, 1_400}) {
            final Spectrum of = new Fourier(16_384).spectrum(heard(new RotorFacts(revs, 1_000, 0)), RATE);
            assertEquals(revs / 60 * 3, of.hertz(of.strongest(10, 400)), of.apart());
        }
    }

    @Test
    void harderPushedFasterTurnedOrWithAirFromTheSideItIsLouder() {
        final double usual = level(new RotorFacts(1_000, 1_000, 0));
        assertTrue(level(new RotorFacts(1_000, 1_400, 0)) > 1.1 * usual);
        assertTrue(level(new RotorFacts(1_300, 1_000, 0)) > 1.1 * usual);
        assertTrue(level(new RotorFacts(1_000, 1_000, 25)) > 1.1 * usual);
    }

    /** Its blades hitting what each other leave, it knocks as each goes by, far over how loud it is between. */
    @Test
    void slappingItIsHarderHeard() {
        final double clear = most(heard(new RotorFacts(1_000, 1_000, 10)));
        assertTrue(most(heard(new RotorFacts(1_000, 1_000, 10, 1))) > 1.5 * clear);
    }

    private double most(final double[] samples) {
        return Arrays.stream(samples).map(Math::abs).max().orElseThrow();
    }

    @Test
    void standingItIsNotHeard() {
        assertEquals(0, level(new RotorFacts()), 1e-9);
    }

    /** Told something else all at once, it goes there across the step, with no click. */
    @Test
    void whatItIsToldChangingItDoesNotClick() {
        final List<RotorFacts> told = IntStream.range(0, 40).mapToObj(step -> step % 10 < 5 ? new RotorFacts(1_000,
                1_000, 0) : new RotorFacts(1_050, 1_300, 5)).toList();
        final double[] changing = new Rendering().rendered(voice, told);
        assertTrue(steepest(changing) < 1.6 * steepest(heard(new RotorFacts(1_050, 1_300, 5))));
    }

    private double steepest(final double[] samples) {
        return IntStream.range(1, samples.length).mapToDouble(i -> Math.abs(samples[i] - samples[i - 1])).max()
                .orElseThrow();
    }
}
