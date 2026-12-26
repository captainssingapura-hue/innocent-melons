package melons.innocent.demos.village;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What it costs the village that mirrors show what stands across from them: a frame drawn by rays from several
 * places, with mirrors showing the sky and the ground only and again with them showing what a ray their way meets,
 * turn about. It says figures, writes a picture of each, and holds only that the validation layer is silent.
 */
@Tag("slow")
class VillageMirrorsTest {

    private Camera looking(final Vec3 eye, final double yaw, final double down) {
        final double round = Math.toRadians(yaw);
        final double tilt = Math.toRadians(down);
        final Vec3 ahead = new Vec3(Math.sin(round) * Math.cos(tilt), -Math.sin(tilt), Math.cos(round)
                * Math.cos(tilt));
        final Vec3 right = new Vec3(Math.cos(round), 0, -Math.sin(round));
        return new Camera(eye, right, right.cross(ahead).times(-1), ahead, 48, 10);
    }

    @Test
    void whatMirrorsCostTheVillageFromItsCarParkItsLakeItsLaneAndItsForest() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Village village = new Village(8);
        final List<Camera> cameras = List.of(looking(new Vec3(6_600, 300, -3_400), 90, 6), looking(new Vec3(8_200,
                170, -3_400), 60, 2), looking(new Vec3(0, 400, 0), 180, 8), looking(new Vec3(0, 300, -400), 0, 2),
                looking(village.forest().middle().plus(new Vec3(village.forest().across() / 2 + 3_000, 300, 0)),
                        -90, 0));
        final List<String> named = List.of("the car park", "among the cars", "the lake", "the lane", "the forest");
        final Daylight day = new Daylight();
        // the size of a walk's own window where the surroundings say MIRRORS_LARGE, else 1,920 by 1,080
        final boolean large = System.getenv("MIRRORS_LARGE") != null;
        try (Card card = new Card(); Canvas canvas = card.canvas(large ? 3_840 : 1_920, large ? 2_080 : 1_080)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid laid = new Laid().asking(true);
            try (Place place = new VillagePlace(card, laid); Shaded shadows = new Shaded(card, laid, 4096)) {
                for (int view = 0; view < cameras.size(); view++) {
                    final Camera camera = cameras.get(view);
                    final Framed framed = new Framed(laid, camera, day.light());
                    final Vec3 under = camera.eye().plus(camera.ahead().times(3_000));
                    final Beam beam = new Beam(new Vec3(under.x(), 0, under.z()), day.light().sunTowards(), 12_000,
                            12_000);
                    final Consumer<Pass> all = pass -> {
                        place.drawn(pass, camera);
                        place.seenThrough(pass, camera);
                    };
                    final Runnable without = () -> shadows.drawn(canvas, day.sky(), framed.mirroring(false),
                            Shadowing.RAYS, beam, all, all);
                    final Runnable with = () -> shadows.drawn(canvas, day.sky(), framed.mirroring(true),
                            Shadowing.RAYS, beam, all, all);
                    for (final boolean shown : List.of(false, true)) {
                        (shown ? with : without).run();
                        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", folder.resolve(
                                "mirrors-" + named.get(view).replace(' ', '-') + (shown ? "-on" : "-off") + ".png")
                                .toFile());
                    }
                    timed(without);
                    for (int turn = 0; turn < 3; turn++) {
                        final double plain = timed(without);
                        final double mirrored = timed(with);
                        System.out.printf("MIRRORS: %s: off %.2f ms, on %.2f ms (+%.2f)%n", named.get(view), plain,
                                mirrored, mirrored - plain);
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private double timed(final Runnable frame) {
        for (int warm = 0; warm < 5; warm++) {
            frame.run();
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < 30; picture++) {
            frame.run();
        }
        return (System.nanoTime() - began) / 1e6 / 30;
    }
}
