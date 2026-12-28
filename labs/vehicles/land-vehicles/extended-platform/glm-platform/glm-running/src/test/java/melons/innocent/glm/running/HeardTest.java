package melons.innocent.glm.running;

import java.nio.file.Path;
import java.util.List;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Fourier;
import melons.innocent.sound.core.Rendering;
import melons.innocent.sound.device.WavFile;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonVoice;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * The twin written to files to be judged by ear and by its spectrogram, where {@code -Dsound.evidence=} names a
 * folder: twenty seconds of it pulled from idle to its limit and let back down on the overrun; and five seconds at
 * 2,557 turns a minute, half throttle. Passed over where no folder is named.
 */
class HeardTest {

    @Test
    void theTwinIsWrittenToFilesWhereAFolderIsNamed() {
        final String folder = System.getProperty("sound.evidence", "");
        Assumptions.assumeFalse(folder.isBlank(), "no folder named");
        final PistonSpec twin = new MotorcycleAlone().voice().spec();
        final Sweeps sweeps = new Sweeps();
        written(Path.of(folder, "twin-sweep.wav"), twin, sweeps.pulled(twin.idle(), twin.limit()));
        final List<EngineFacts> steady = sweeps.steady(new EngineFacts(2_557, 0.5, 0.5), 5);
        written(Path.of(folder, "twin-steady-2557.wav"), twin, steady);
        new Charted(new Fourier(131_072).spectrum(new Rendering().rendered(new PistonVoice(twin, 1), steady), 48_000),
                1_000, twin.cycles(2_557)).written(Path.of(folder, "twin-steady-2557-spectrum.png"),
                "the twin at 2,557 rpm, half throttle, half load");
    }

    private void written(final Path path, final PistonSpec twin, final List<EngineFacts> facts) {
        try (WavFile file = new WavFile(path)) {
            file.played(new Block(new Rendering().rendered(new PistonVoice(twin, 1), facts)));
        }
    }
}
