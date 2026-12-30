package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A picture made many times over is, in the mean, the picture made once; and each time no further off than it says. */
class SamplingTest {

    private static final int HIGH = 1080;
    private static final double FOCUS = 1200;
    /** How far from its middle the sun's edge is seen, in degrees. */
    private static final double SUN = 0.2665;

    /** The stop at which the lens of its camera is open 10 cm. */
    private static final double TEN = 36 / 2.0 / Math.tan(Math.toRadians(30)) / 100;

    private final Camera camera = new Camera(new Vec3(100, 200, 300), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0,
            0, 1), 60, 1);
    private final Vec3 shining = new Vec3(0.3, -0.8, 0.5).unit();

    /** Where {@code there} is in a picture {@link #HIGH} pixels wide and high, in pixels. */
    private Vec3 pixels(final Camera by, final Vec3 there) {
        return by.seen(1).clip(by.from(there)).shown().times(HIGH / 2.0);
    }

    @Test
    void madeOnceItIsAsItAlwaysWas() {
        assertSame(camera, new Sampling().taken(camera, 0, HIGH, HIGH, FOCUS));
        assertSame(shining, new Sampling().shining(shining, 0));
    }

    @Test
    void whatIsInFocusStaysWithinItsPixelAndWhatIsFarOffGoesRoundWhereItWas() {
        for (final int times : new int[] {2, 7, 16, 32, 64}) {
            final Sampling sampling = new Sampling(times, 0.5, TEN);
            final Vec3 focused = camera.eye().plus(new Vec3(150, -80, FOCUS));
            final Vec3 far = camera.eye().plus(new Vec3(0, 0, 1_000_000));
            Vec3 mean = new Vec3(0, 0, 0);
            double most = 0;
            for (int time = 0; time < times; time++) {
                final Camera taken = sampling.taken(camera, time, HIGH, HIGH, FOCUS);
                final Vec3 off = pixels(taken, focused).minus(pixels(camera, focused));
                assertTrue(Math.abs(off.x()) <= 0.5 + 1e-6 && Math.abs(off.y()) <= 0.5 + 1e-6, times + ": " + off);
                final Vec3 gone = pixels(taken, far).minus(pixels(camera, far));
                mean = mean.plus(gone.times(1.0 / times));
                most = Math.max(most, Math.hypot(gone.x(), gone.y()));
            }
            // half the lens, as it is seen from what is in focus
            final double blur = 5 / FOCUS * HIGH / 2 / Math.tan(Math.toRadians(30));
            assertTrue(most > blur * 0.6 && most < blur + 1, times + ": " + most + " of " + blur);
            assertTrue(Math.hypot(mean.x(), mean.y()) < 0.5 + blur / Math.sqrt(times), times + ": " + mean);
        }
    }

    @Test
    void withWhatIsLookedAtAtTheLensOrNoLensAllIsInFocus() {
        for (int time = 0; time < 16; time++) {
            assertEquals(camera.eye(), new Sampling(16, 0.5, TEN).taken(camera, time, HIGH, HIGH, 50).eye());
            assertEquals(camera.eye(), new Sampling(16, 0.5, 0).taken(camera, time, HIGH, HIGH, FOCUS).eye());
        }
    }

    @Test
    void theSunShinesFromAllOverItselfAndNowhereElse() {
        for (final Vec3 towards : new Vec3[] {shining, new Vec3(0, -1, 0)}) {
            final Sampling sampling = new Sampling(32, 0.5, 0);
            Vec3 mean = new Vec3(0, 0, 0);
            final Set<Vec3> all = new HashSet<>();
            for (int time = 0; time < 32; time++) {
                final Vec3 from = sampling.shining(towards, time);
                assertTrue(Math.toDegrees(Math.acos(Math.min(1, from.dot(towards)))) <= SUN + 1e-9);
                mean = mean.plus(from.times(1.0 / 32));
                all.add(from);
            }
            assertEquals(32, all.size());
            assertTrue(Math.toDegrees(Math.acos(Math.min(1, mean.unit().dot(towards)))) < SUN / 10);
        }
    }

    @Test
    void aPictureMadeNoTimesOrAShutterOpenTooLongIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Sampling(0, 0.5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Sampling(16, 1.5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Sampling(16, 0.5, -1));
    }
}
