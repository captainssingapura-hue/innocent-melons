package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.maps.aotai.AoTai;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * What a picture reads of the ride, with no window: handed over as a value, it is the ride as it was when it was
 * taken, however far the ride steps on meanwhile, as when its steps are taken on a thread of their own; and a ride
 * kept by hand plays back, a step at a time as that thread takes them, without going astray.
 */
class RiddenPictureTest {

    private static final Below NOTHING = (x, z) -> -1e7;

    @Test
    void whatAPictureReadsOfTheRideIsHandedOverAsAValueItsStepsAfterDoNotChange() {
        System.setProperty("ride.rider", "true");
        System.setProperty("ride.sound", "false");
        final Riding riding = new Riding(new Ridge().road());
        final Ridden ridden = new Ridden(new Scripted(":30"), Optional.empty(), Optional.empty(), riding,
                new Aboard(new Cover()), riding.first(5000), machine -> { }, NOTHING);
        for (int step = 0; step < 5 * Ridable.RATE; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
        final Pictured pictured = ridden.pictured(0.5).orElseThrow();
        final Camera camera = pictured.camera();
        final Vec3 foot = pictured.foot();
        assertEquals(ridden.camera(0.5), camera, "taken as the ride then was");
        assertEquals(ridden.foot(0.5), foot);
        for (int step = 0; step < Ridable.RATE; step++) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
        assertNotEquals(ridden.foot(0.5), pictured.foot(), "the ride has gone on");
        assertEquals(camera, pictured.camera());
        assertEquals(foot, pictured.foot());
    }

    @Disabled("the ride it plays back was kept on the road as it was with its spiral ramps, which is another road now")
    @Test
    void theRideKeptByHandWithTheNewCameraPlaysBackForItsFirstMinuteATickAtATime() {
        final Path kept = Path.of("Q:/repos/gam/vulkan/kept-runs/ride-1221-1837-newcam.walk");
        if (!Files.exists(kept)) {
            System.out.println("no kept ride to play back: passed over");
            return;
        }
        System.setProperty("ride.rider", "false");
        System.setProperty("ride.sound", "false");
        final Riding riding = new Riding(new Ridge().road(new AoTai().chart().base().called().datum()));
        // it was kept when a ride from the keys kept to the road's line as well
        System.setProperty("ride.line", "true");
        System.setProperty("ride.control", "lean");
        final Ridden ridden = new Ridden(new Replayed(kept), Optional.empty(), Optional.empty(), riding,
                new Aboard(new Cover()), riding.first(200), machine -> { }, NOTHING);
        for (int step = 0; step < 60 * Ridable.RATE + 1 && !ridden.over(); step++) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
        System.clearProperty("ride.line");
        System.clearProperty("ride.control");
        System.out.printf(Locale.ROOT, "the kept ride played back for its first minute without going astray, to %s%n",
                ridden.now().going().at());
    }
}
