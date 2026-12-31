package melons.innocent.sound.voices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.core.Spectrum;
import org.junit.jupiter.api.Test;

class FanJetVoiceTest {

    private static final int RATE = 48_000;

    private final FanJetVoice voice = new FanJetVoice(new FanJetSpec(4_600, 1, 18, 0.02, 0.05, 0.3), 1);

    /** The second of two seconds of it, told {@code facts} all along. */
    private double[] heard(final EngineFacts facts) {
        return Arrays.copyOfRange(new Rendering().rendered(voice, Collections.nCopies(240, facts)), RATE, 2 * RATE);
    }

    private double level(final EngineFacts facts) {
        return new Block(heard(facts)).level();
    }

    @Test
    void itsWhineIsItsBladesGoingBy() {
        final Spectrum of = new Fourier(16_384).spectrum(heard(new EngineFacts(3_400, 1, 0)), RATE);
        assertEquals(3_400 / 60.0 * 18, of.hertz(of.strongest(800, 1_300)), 3 * of.apart());
    }

    @Test
    void itRoarsForHowHardItPullsAndStoppedItIsNotHeard() {
        assertTrue(level(new EngineFacts(3_400, 1, 0.9)) > 1.5 * level(new EngineFacts(3_400, 1, 0.2)));
        assertEquals(0, level(new EngineFacts(0)), 1e-9);
    }

    /** Its tips faster than sound, it buzzes at a few times as often as it turns; slower, it does not. */
    @Test
    void itBuzzesOnlyWithItsFanNearlyAllTheWayUp() {
        assertTrue(buzz(4_500) > 3 * buzz(3_400));
    }

    /** How much of it is at five times as often as it turns. */
    private double buzz(final double revs) {
        final double[] samples = heard(new EngineFacts(revs, 1, 0));
        double along = 0;
        double across = 0;
        for (int k = 0; k < samples.length; k++) {
            along += samples[k] * Math.cos(2 * Math.PI * 5 * revs / 60 * k / RATE);
            across += samples[k] * Math.sin(2 * Math.PI * 5 * revs / 60 * k / RATE);
        }
        return Math.hypot(along, across) / samples.length;
    }
}
