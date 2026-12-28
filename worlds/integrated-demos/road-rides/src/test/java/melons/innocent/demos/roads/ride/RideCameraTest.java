package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.maps.aotai.AoTai;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ride's camera, with no window: it and the motorcycle it follows are of one moment, so the machine does not
 * shiver against it; the view from the rider's own eyes stays at the seated rider's eyes through a bend, and the
 * rider is drawn without its head there but keeps it for its shadow; a V pressed changes the view, at the same step
 * when a kept run of it is played again; and a ride the user kept by hand plays back as it was ridden.
 */
@Tag("slow")
class RideCameraTest {

    private static final Below NOTHING = (x, z) -> -1e7;

    /** Whether the rider rides is each test's own to say, and nobody's after it. */
    @AfterEach
    void theRiderIsLeftToTheNext() {
        System.clearProperty("ride.rider");
    }

    /** A ride told by {@code source} from {@code along} metres along the road, the rider riding it where said. */
    private Ridden ridden(final Source source, final Riding riding, final Aboard aboard, final double along,
                          final boolean rider) {
        System.setProperty("ride.rider", Boolean.toString(rider));
        System.setProperty("ride.sound", "false");
        return new Ridden(source, Optional.empty(), Optional.empty(), riding, aboard, riding.first(along),
                machine -> { }, NOTHING);
    }

    @Test
    void theCamerasEyeKeepsOneDistanceFromTheMachineAtEveryShareOfAStep() {
        final Ridden ridden = ridden(new Scripted(":60"), new Riding(new Ridge().road()), new Aboard(new Cover()), 5000,
                true);
        for (int step = 0; step < 20 * Ridable.RATE; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
        double worst = 0;
        for (int step = 0; step < 120; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
            double least = Double.MAX_VALUE;
            double most = 0;
            for (final double blend : new double[] {0, 0.25, 0.5, 0.75}) {
                final double apart = ridden.camera(blend).eye().minus(ridden.foot(blend)).length();
                least = Math.min(least, apart);
                most = Math.max(most, apart);
            }
            worst = Math.max(worst, most - least);
        }
        System.out.printf(Locale.ROOT, "at %.0f km/h, the camera's eye was at most %.4f cm nearer or further from the"
                + " machine within a step%n", ridden.motion().orElseThrow().hourly(), worst);
        assertTrue(worst < 0.1, "the machine shivers by " + worst + " cm against the camera");
    }

    @Test
    void theViewFromTheSaddleIsAtTheSeatedRidersEyesThroughABendAndItsHeadIsLeftOut() throws InterruptedException {
        final Riding riding = new Riding(new Ridge().road());
        final Aboard aboard = new Aboard(new Cover());
        final long began = System.nanoTime();
        while (aboard.waits().contains("SEATED") || aboard.waits().contains("MADE")) {
            assertTrue(System.nanoTime() - began < 300e9, "the rider was seated");
            Thread.sleep(100);
        }
        final Ridden ridden = ridden(new Scripted("V;:90"), riding, aboard, 200, true);
        final Saddle saddle = new Saddle(new Placing(riding.bike()), aboard);
        double worst = 0;
        double leaned = 0;
        for (int step = 0; step < 90 * Ridable.RATE; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
            if (!ridden.own()) {
                continue;
            }
            final Vec3 eye = ridden.camera(0.5).eye();
            worst = Math.max(worst, eye.minus(saddle.eyes(new Blended(ridden.before(), ridden.now()).shown(0.5)))
                    .length());
            leaned = Math.max(leaned, Math.abs(ridden.now().own().lean()));
        }
        System.out.printf(Locale.ROOT, "from the saddle, the eye at most %.3f cm from the rider's eyes, leaning up to"
                + " %.1f degrees%n", worst, Math.toDegrees(leaned));
        assertTrue(ridden.own(), "V gave the view from the saddle");
        assertTrue(leaned > Math.toRadians(5), "it went through a bend");
        assertTrue(worst < 1, "the eye " + worst + " cm from the rider's eyes");
        assertTrue(ridden.headless(false), "drawn from its eyes, the rider has no head");
        assertFalse(ridden.headless(true), "gathered for rays, the rider keeps its head for its shadow");
    }

    @Test
    void aPressedVChangesTheViewAtTheSameStepWhenAKeptRunIsPlayedAgain() throws IOException {
        final Riding riding = new Riding(new Ridge().road());
        final Aboard aboard = new Aboard(new Cover());
        final Path kept = Files.createTempFile("ride", ".walk");
        try (Keeping keeping = new Keeping(kept, "a ride")) {
            System.setProperty("ride.rider", "false");
            final Ridden ridden = new Ridden(new Scripted(":0.5;V;:1"), Optional.of(keeping), Optional.empty(),
                    riding, aboard, riding.first(200), machine -> { }, NOTHING);
            stepped(ridden, 30);
            assertFalse(ridden.own());
            stepped(ridden, 120);
            assertTrue(ridden.own());
        }
        final Ridden again = ridden(new Replayed(kept), riding, aboard, 200, false);
        stepped(again, 30);
        assertFalse(again.own());
        stepped(again, 120);
        assertTrue(again.own(), "played again, V changed the view as it did");
    }

    /** {@code ridden} taken on by {@code steps} of its steps. */
    private void stepped(final Ridden ridden, final int steps) {
        for (int step = 0; step < steps; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
    }

    @Disabled("the ride it plays back was kept on the road as it was with its spiral ramps, which is another road now")
    @Test
    void aRideKeptByHandPlaysBackAsItWasRiddenForItsFirstMinute() {
        final Path kept = Path.of("Q:/repos/gam/vulkan/kept-runs/yours-1514.walk");
        if (!Files.exists(kept)) {
            System.out.println("no kept ride to play back: passed over");
            return;
        }
        final Riding riding = new Riding(new Ridge().road(new AoTai().chart().base().called().datum()));
        // it was kept when a ride from the keys kept to the road's line as well
        System.setProperty("ride.line", "true");
        System.setProperty("ride.control", "lean");
        try {
            final Ridden ridden = ridden(new Replayed(kept), riding, new Aboard(new Cover()), 200, false);
            for (int step = 0; step < 60 * Ridable.RATE + 1; step++) {
                ridden.stepped(1.0 / Ridable.RATE);
            }
        } finally {
            System.clearProperty("ride.line");
            System.clearProperty("ride.control");
        }
        System.out.printf(Locale.ROOT, "the kept ride played back for %d steps without going astray%n",
                60 * Ridable.RATE);
    }
}
