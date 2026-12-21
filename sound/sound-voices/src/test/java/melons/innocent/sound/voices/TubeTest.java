package melons.innocent.sound.voices;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Spectrum;
import org.junit.jupiter.api.Test;

/**
 * A tube struck once rings at the note its length gives: a quarter wave from a shut end to an open one, a half wave
 * between two ends alike, within a few in a hundred.
 */
class TubeTest {

    @Test
    void aTubeRingsAtTheNoteItsLengthGives() {
        for (final Tube tube : new Tube[] {new Tube(0.8, 500, 0.9, -0.5, 0.6), new Tube(0.55, 500, 0.95, -0.9, 0.8),
                new Tube(0.73, 420, -0.4, -0.85, 0.5), new Tube(0.32, 343, 0.9, -0.85, 0.6)}) {
            final Rails.Running running = tube.still(48_000).running();
            final double[] rung = new double[65_536];
            for (int i = 0; i < rung.length; i++) {
                rung[i] = running.passed(i == 0 ? 1 : 0, tube);
            }
            final Spectrum spectrum = new Fourier(65_536).spectrum(rung, 48_000);
            final double heard = spectrum.hertz(spectrum.strongest(0.5 * tube.note(), 1.5 * tube.note()));
            System.out.println(String.format(Locale.ROOT, "a tube of %.2f m: %.1f Hz by its length, %.1f Hz heard",
                    tube.length(), tube.note(), heard));
            assertEquals(tube.note(), heard, 0.03 * tube.note());
        }
    }
}
