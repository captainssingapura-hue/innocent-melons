package melons.innocent.sound.voices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import org.junit.jupiter.api.Test;

class GasTurbineVoiceTest {

    private static final int RATE = 48_000;

    private final GasTurbine spec = new GasTurbine(42_000, 1, 4, 0.02, 0.3);
    private final GasTurbineVoice voice = new GasTurbineVoice(spec, 1);

    /** The second of two seconds of it, told {@code facts} all along. */
    private double[] heard(final EngineFacts facts) {
        return Arrays.copyOfRange(new Rendering().rendered(voice, Collections.nCopies(240, facts)), RATE, 2 * RATE);
    }

    private double level(final EngineFacts facts) {
        return new Block(heard(facts)).level();
    }

    @Test
    void itsWhineFollowsHowFastItSpins() {
        for (final double revs : new double[] {27_000, 36_000, 42_000}) {
            final Spectrum of = new Fourier(16_384).spectrum(heard(new EngineFacts(revs, 1, 0)), RATE);
            assertEquals(revs / 60 * 4, of.hertz(of.strongest(1_500, 3_500)), 3 * of.apart());
        }
    }

    @Test
    void harderWorkedOrFasterItIsLouderAndStoppedItIsNotHeard() {
        final double usual = level(new EngineFacts(36_000, 1, 0.4));
        assertTrue(level(new EngineFacts(36_000, 1, 0.9)) > 1.3 * usual);
        assertTrue(level(new EngineFacts(41_000, 1, 0.4)) > 1.1 * usual);
        assertEquals(0, level(new EngineFacts(0)), 1e-9);
    }

    @Test
    void whatItIsToldChangingItDoesNotClick() {
        final List<EngineFacts> told = IntStream.range(0, 40).mapToObj(step -> step % 10 < 5 ? new EngineFacts(38_000,
                1, 0.5) : new EngineFacts(39_000, 1, 0.7)).toList();
        assertTrue(steepest(new Rendering().rendered(voice, told)) < 1.3 * steepest(heard(new EngineFacts(39_000, 1,
                0.7))));
    }

    private double steepest(final double[] samples) {
        return IntStream.range(1, samples.length).mapToDouble(i -> Math.abs(samples[i] - samples[i - 1])).max()
                .orElseThrow();
    }
}
