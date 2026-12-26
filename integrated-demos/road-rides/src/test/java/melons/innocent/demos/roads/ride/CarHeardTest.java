package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Below;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import melons.innocent.core.gauges.Gauges;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The cars heard with no window and no speakers: the large SUV breathing freely, the saloon turbocharged, as their
 * drivetrains are; a drive of either filmed writes its track with exactly a step of sound to each step of the film's
 * length; and the slow parts of its sound made before its first step, so that step costs little more than the next.
 */
@Tag("slow")
class CarHeardTest {

    private static final Below NOTHING = (x, z) -> -1e7;
    private static final int SAMPLES = 400;

    private final Ridable road = new Ridge().road();
    private final Stated.Read read = road.read();

    /** A drive of the saloon or the SUV, told by {@code script}, from 50 metres along the road. */
    private CarDriven driven(final String script, final boolean saloon) {
        return driven(script, new CarRiding(road, read, new GlmCar(saloon)));
    }

    /** A drive of {@code riding}'s car, told by {@code script}, from 50 metres along the road. */
    private CarDriven driven(final String script, final CarRiding riding) {
        return new CarDriven(new Scripted(script), Optional.empty(), Optional.empty(), riding, riding.first(50),
                car -> { }, NOTHING);
    }

    @Test
    void theSuvIsHeardBreathingFreelyAndTheSaloonTurbocharged() {
        final Voices suv = new Voices(new GlmCar(false));
        final Voices saloon = new Voices(new GlmCar(true));
        System.out.println("the SUV heard by " + suv.engine().spec().name() + (suv.turbo().isPresent()
                ? " and a turbocharger" : "") + "; the saloon by " + saloon.engine().spec().name() + ", its turbine"
                + " taking " + saloon.engine().spec().turbine().takes()
                + " of each pulse, its turbocharger whistling at"
                + " " + saloon.turbo().map(t -> t.spec().whistle()).orElse(0.0) + " Hz flat out");
        assertTrue(suv.turbo().isEmpty() && !suv.engine().spec().turbine().fitted(), "the SUV breathes freely");
        assertTrue(saloon.turbo().isPresent() && saloon.engine().spec().turbine().fitted(), "the saloon is blown");
    }

    @Test
    void aFilmedDriveWritesExactlyAStepOfSoundToEachStepOfTheFilmsLength(@TempDir final Path folder)
            throws IOException {
        // another test of the ride may have left its sound off
        System.setProperty("ride.sound", "true");
        for (final boolean saloon : List.of(false, true)) {
            final CarDriven driven = driven("W:3;S:1;:1", saloon);
            final Path track = folder.resolve((saloon ? "saloon" : "suv") + ".wav");
            assertTrue(driven.recording(track), "it is heard");
            while (!driven.over()) {
                driven.stepped(1.0 / Ridable.RATE);
            }
            driven.ended();
            final long steps = Math.round(driven.seconds() * Ridable.RATE);
            final long samples = (Files.size(track) - 44) / 2;
            final short[] heard = new short[(int) samples];
            final byte[] bytes = Files.readAllBytes(track);
            for (int i = 0; i < heard.length; i++) {
                heard[i] = (short) (bytes[44 + 2 * i] & 0xff | bytes[45 + 2 * i] << 8);
            }
            final int loudest = Arrays.stream(toInts(heard)).map(Math::abs).max().orElse(0);
            System.out.println(String.format(Locale.ROOT, "%s: a film of %.3f s, %d steps; its track %d samples,"
                    + " loudest %.3f of full scale", saloon ? "the saloon" : "the SUV", driven.seconds(), steps,
                    samples, loudest / 32_767.0));
            assertEquals(steps * SAMPLES, samples, "a step of sound to each step of the film");
            assertTrue(loudest > 1_000 && loudest < 32_767, "heard, and never at full scale");
        }
    }

    @Test
    void itsFirstStepCostsLittleMoreThanTheNextForItsSoundWasMadeBeforeIt() {
        System.setProperty("sound", "false");
        try {
            final CarDriven warm = driven("W:2", true);
            warm.gauged(new Gauges());
            while (!warm.over()) {
                warm.stepped(1.0 / Ridable.RATE);
            }
            warm.ended();
            final CarRiding riding = new CarRiding(road, read, new GlmCar(true));
            final long made = System.nanoTime();
            final CarDriven driven = driven("W:2", riding);
            final double making = (System.nanoTime() - made) / 1e6;
            final long gauging = System.nanoTime();
            driven.gauged(new Gauges());
            final double gauged = (System.nanoTime() - gauging) / 1e6;
            final double[] each = new double[120];
            for (int s = 0; s < each.length; s++) {
                final long began = System.nanoTime();
                driven.stepped(1.0 / Ridable.RATE);
                each[s] = (System.nanoTime() - began) / 1e6;
            }
            driven.ended();
            final double[] rest = Arrays.copyOfRange(each, 1, each.length);
            Arrays.sort(rest);
            System.out.println(String.format(Locale.ROOT, "the saloon's drive made in %.1f ms (its voices with it),"
                    + " gauged in %.1f ms (the speakers opened there); its first step %.2f ms, the median of the next"
                    + " %.2f ms, the longest %.2f ms", making, gauged, each[0], rest[rest.length / 2],
                    rest[rest.length - 1]));
            assertTrue(each[0] < 5, "its first step cheap: " + each[0] + " ms");
        } finally {
            System.clearProperty("sound");
        }
    }

    private int[] toInts(final short[] s) {
        final int[] out = new int[s.length];
        for (int i = 0; i < s.length; i++) {
            out[i] = s[i];
        }
        return out;
    }
}
