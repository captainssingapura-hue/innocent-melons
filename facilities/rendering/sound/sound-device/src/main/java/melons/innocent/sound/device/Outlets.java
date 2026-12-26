package melons.innocent.sound.device;

import java.nio.file.Path;
import javax.sound.sampled.LineUnavailableException;
import melons.innocent.sound.core.Rate;

/**
 * Where a run's sound goes, chosen: live, the speakers, unless {@code -Dsound=false} or the asker says none is
 * wanted, or there is no line to be had, where it is silence that says why; filmed, a file.
 *
 * @param rate the sound's rate
 */
public record Outlets(Rate rate) {

    /** At 48,000 samples a second. */
    public Outlets() {
        this(new Rate());
    }

    /** The speakers where {@code wanted} and {@code -Dsound} is not false and a line can be had; else silence. */
    public Destination live(final boolean wanted) {
        if (!wanted || "false".equals(System.getProperty("sound", "true"))) {
            return new Silence(false, "no sound was wanted");
        }
        try {
            return new Speakers(rate, 0.05);
        } catch (final LineUnavailableException | IllegalArgumentException | SecurityException none) {
            return new Silence(false, "no line to the speakers could be had (" + none.getMessage() + ")");
        }
    }

    /** A WAV file at {@code path}. */
    public Destination file(final Path path) {
        return new WavFile(path, rate);
    }
}
