package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Tunings;
import melons.innocent.sound.device.Silence;
import melons.innocent.sound.device.WavFile;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * The cars' sound written to files to be judged by ear and by their spectrograms, where {@code -Dsound.evidence=}
 * names a folder: each car driven on the road by its own engine and drivetrain, steered by a simple rule, the throttle
 * as said: the SUV and the saloon idling and then pulled flat out up through their gears and let go; and the saloon on
 * and off its throttle, on boost, again and again. Passed over where no folder is named.
 */
class CarSoundsWrittenTest {

    private final Ridable road = new Ridge().road();
    private final Stated.Read read = road.read();

    @Test
    void theCarsAreWrittenToFilesWhereAFolderIsNamed() throws Exception {
        final String folder = System.getProperty("sound.evidence", "");
        Assumptions.assumeFalse(folder.isBlank(), "no folder named");
        Files.createDirectories(Path.of(folder));
        final double[][] pulled = {{2.5, 0, 0, 0}, {13, 1, 0, 0}, {3, 0, 0, 0}};
        // up a gear by hand after three seconds, and held there, so lifting off changes none; braked while off
        final double[][] onAndOff = {{1, 0, 0, 0}, {3, 1, 0, 0}, {1.5, 1, 1, 0}, {1.5, 0, 0, 0.5}, {2.5, 1, 0, 0},
            {1.5, 0, 0, 0.5}, {2.5, 1, 0, 0}, {1.5, 0, 0, 0.5}, {2, 1, 0, 0}, {2, 0, 0, 0}};
        written(Path.of(folder, "suv-pulled-through-the-gears"), false, pulled, "the GLM SUV's V6, idling, then"
                + " pulled flat out up through its gears and let go");
        written(Path.of(folder, "santana-pulled-through-the-gears"), true, pulled, "the GLM saloon's turbocharged V6,"
                + " idling, then pulled flat out up through its gears and let go");
        written(Path.of(folder, "santana-on-and-off-boost"), true, onAndOff, "the GLM saloon's turbocharged V6, on"
                + " and off its throttle on boost");
    }

    /**
     * The car driven as {@code program} says (seconds, throttle, a gear up or down at its first step, brake),
     * written to {@code name}.wav and .png.
     */
    private void written(final Path name, final boolean saloon, final double[][] program, final String title) {
        final CarRiding riding = new CarRiding(road, read, new GlmCar(saloon));
        final Sampled sampled = read.sampled();
        final Grip engine = new Grip(new Explaining(false));
        Gripped now = riding.first(50);
        final List<double[]> said = new ArrayList<>();
        final List<String> gears = new ArrayList<>();
        final Silence heard = new Silence();
        long step = 0;
        double fastest = 0;
        double boosted = 0;
        try (Sounding sounding = new Sounding(new Voices(riding.car()).heard(now.drive()), new Tunings().truly(),
                heard)) {
            for (final double[] part : program) {
                for (int s = 0; s < Math.round(part[0] * Ridable.RATE); s++) {
                    final Tick tick = new Tick(step++, Ridable.RATE);
                    now = engine.simulated(now, tick, List.of(new Told(part[1], part[3], steer(now, sampled), 0,
                            s == 0 ? (int) part[2] : 0))).state();
                    sounding.stepped(now, tick);
                    final double boost = riding.car().unit().engine().boost(new Spoken(now.drive()).engine())
                            .orElse(0);
                    said.add(new double[] {now.drive().rpm(), boost});
                    gears.add(now.drive().gear());
                    fastest = Math.max(fastest, now.speed());
                    boosted = Math.max(boosted, boost);
                }
            }
        }
        final double[] samples = heard.heard();
        try (WavFile file = new WavFile(name.resolveSibling(name.getFileName() + ".wav"))) {
            file.played(new Block(samples));
        }
        new Spectrogram(samples, said.stream().mapToDouble(d -> d[0]).toArray(), said.stream().mapToDouble(d -> d[1])
                .toArray(), gears.toArray(String[]::new)).written(name.resolveSibling(name.getFileName() + ".png"),
                title);
        double most = 0;
        for (final double x : samples) {
            most = Math.max(most, Math.abs(x));
        }
        System.out.println(String.format(Locale.ROOT, "%s: %.1f s, up to %.0f km/h, in gear %s at the end, boost %.2f"
                + " at most; loudest %.3f", name.getFileName(), samples.length / 48_000.0, fastest * 3.6,
                gears.getLast(), boosted, most));
        assertTrue(most <= 1 && most > 0.05, "heard, within full scale");
    }

    /** How the simple rule steers {@code now} on {@code road}: for the bend ahead and back toward its line. */
    private double steer(final Gripped now, final Sampled road) {
        final double speed = now.speed();
        final Lie soon = road.at(Math.min(road.length(), now.own().along() + speed * 0.3));
        final double pull = speed * speed * soon.bend() - 1.2 * now.own().aside() - 2.0 * speed * Math.sin(now
                .own().off());
        final double most = now.most(pull >= 0);
        return most > 1e-6 ? Math.clamp(pull / most, -1, 1) : 0;
    }
}
