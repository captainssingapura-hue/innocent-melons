package melons.innocent.sound.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A sine seen for what it is: its frequency, and its strength, a full-scale sine's coming to one. */
class FourierTest {

    @Test
    void aSineIsSeenAtItsFrequencyAndItsStrength() {
        final int rate = 48_000;
        final double[] s = new double[65_536];
        for (int i = 0; i < s.length; i++) {
            s[i] = 0.5 * StrictMath.sin(2 * StrictMath.PI * 1_000 * i / rate) + 0.1 * StrictMath.sin(2
                    * StrictMath.PI * 3_000 * i / rate);
        }
        final Spectrum spectrum = new Fourier(65_536).spectrum(s, rate);
        final int top = spectrum.strongest(20, 20_000);
        assertEquals(1_000, spectrum.hertz(top), spectrum.apart());
        assertEquals(20 * Math.log10(0.5), spectrum.near(1_000), 1.6);
        assertEquals(20 * Math.log10(0.1), spectrum.near(3_000), 1.6);
        assertTrue(spectrum.near(2_000) < -100, "and nothing where there is nothing");
        assertThrows(IllegalArgumentException.class, () -> new Fourier(1_000));
    }
}
