package melons.innocent.grounds.real;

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
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Smoothed;
import melons.innocent.grounds.walk.LandPlace;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Ao-Tai ridge on the card as it was and drawn finer near the eye, from the same eyes: 19 m over a slope near the
 * road looking along the ridge, on foot on a steep slope, over the ridge's crest, and 600 m up; what is drawn, what it
 * holds on the card, and how long a picture takes at 1,920 by 1,080, plainly and with shadows by rays. Pictures go to
 * {@code -Dbench.pictures=} where said. It says figures, and runs only with {@code -Dbench.measure=true}.
 */
class FinerOnTheCardTest {

    private static final int WARMED = 15;
    private static final int TIMED = 60;

    /** An eye at {@code eye} looking {@code yaw} round from along and {@code down} degrees under level. */
    private Camera looking(final Vec3 eye, final double yaw, final double down) {
        final double r = Math.toRadians(yaw);
        final double p = Math.toRadians(down);
        return new Camera(eye, new Vec3(Math.cos(r), 0, -Math.sin(r)), new Vec3(Math.sin(r) * Math.sin(p),
                Math.cos(p), Math.cos(r) * Math.sin(p)), new Vec3(Math.sin(r) * Math.cos(p), -Math.sin(p),
                Math.cos(r) * Math.cos(p)), 48, 10);
    }

    private double timed(final Runnable frame) {
        for (int warm = 0; warm < WARMED; warm++) {
            frame.run();
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < TIMED; picture++) {
            frame.run();
        }
        return (System.nanoTime() - began) / 1e6 / TIMED;
    }

    /** The eyes looked from, each a name, where it is, which way round and how far down it looks. */
    private record Eye(String name, Vec3 at, double yaw, double down) {
    }

    private List<Eye> eyes(final Relief relief, final Smoothed smooth) {
        final double x = 384_200;
        final double z = -564_000;
        // the steepest spot within 300 m, and the highest within 1.5 km, of where the road along the ridge begins
        double[] steep = {x, z, 0};
        double[] high = {x, z, -1e9};
        for (double dx = -150_000; dx <= 150_000; dx += 1_000) {
            for (double dz = -150_000; dz <= 150_000; dz += 1_000) {
                final double h = relief.natural(x + dx, z + dz);
                high = h > high[2] ? new double[] {x + dx, z + dz, h} : high;
                final Spot climbs = smooth.slope(x + dx, z + dz);
                final double grade = Math.hypot(climbs.across(), climbs.along());
                if (Math.hypot(dx, dz) <= 30_000 && grade > steep[2]) {
                    steep = new double[] {x + dx, z + dz, grade};
                }
            }
        }
        final Spot climbs = smooth.slope(steep[0], steep[1]);
        final double downhill = Math.toDegrees(Math.atan2(-climbs.across(), -climbs.along()));
        System.out.printf("the steepest spot near: %.0f, %.0f m, %.0f%% ; the crest %.0f, %.0f m, %.0f m up%n",
                steep[0] / 100, steep[1] / 100, steep[2] * 100, high[0] / 100, high[1] / 100, high[2] / 100);
        return List.of(new Eye("ridge-19m", new Vec3(x, relief.natural(x, z) + 1_900, z), 90, 8),
                new Eye("on-foot-steep", new Vec3(steep[0], relief.natural(steep[0], steep[1]) + 170, steep[1]),
                        downhill + 90, 15),
                new Eye("crest", new Vec3(high[0] - 25_000, high[2] + 1_000, high[1] - 25_000), 45, 4),
                new Eye("600m-up", new Vec3(x, relief.natural(x, z) + 60_000, z), 90, 20));
    }

    @Test
    void theRidgeDrawnFinerNearTheEyeAgainstAsItWasFromTheSameEyes() throws IOException, InterruptedException {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "measured only when asked");
        final Elevation elevation = new Elevation();
        final Place place = new Place("aotai");
        Assumptions.assumeTrue(elevation.has(place.southmost(), place.westmost()) && elevation.has(
                place.northmost(), place.eastmost()), "the elevation cache has not the files");
        final Sampled heights = new Sampled(new Gathering(place).leaves());
        final RealLand fine = new RealLand(place, heights, Integer.getInteger("land.fine", 5));
        final List<Eye> eyes = eyes(fine.relief(), (Smoothed) fine.shape());
        final Optional<Path> pictures = Optional.ofNullable(System.getProperty("bench.pictures")).map(Path::of);
        if (pictures.isPresent()) {
            Files.createDirectories(pictures.get());
        }
        for (final RealLand real : List.of(new RealLand(place, heights, 0), fine)) {
            final String when = real.relief().fine() == 0 ? "before" : "after";
            try (Card card = new Card(); Canvas full = card.canvas(Integer.getInteger("bench.wide", 1_920),
                    Integer.getInteger("bench.high", 1_080))) {
                final Laid laid = new Laid().asking(card.rays());
                try (LandPlace land = new LandPlace(card, laid, real.land(), Optional.empty(), real.said());
                     Shaded shadows = new Shaded(card, laid, 4_096)) {
                    final List<Eye> warmedFirst = new java.util.ArrayList<>(List.of(new Eye("warming", eyes.get(0).at(),
                            eyes.get(0).yaw(), eyes.get(0).down())));
                    warmedFirst.addAll(eyes);
                    for (final Eye eye : warmedFirst) {
                        final Camera camera = looking(eye.at(), eye.yaw(), eye.down());
                        land.readied(camera);
                        for (int waited = 0; !land.settled() && waited < 6_000; waited++) {
                            Thread.sleep(4);
                            land.readied(camera);
                        }
                        final Daylight day = new Daylight();
                        final Consumer<Pass> all = pass -> land.drawn(pass, camera);
                        final Framed framed = new Framed(laid, camera, day.light());
                        final Beam beam = new Beam(new Vec3(eye.at().x(), 0, eye.at().z()), day.light().sunTowards(),
                                12_000, 12_000);
                        final double aspect = (double) full.width() / full.height();
                        final Runnable plain = () -> full.drawn(day.sky(), framed.filling(aspect), all);
                        final Runnable rayed = () -> shadows.drawn(full, day.sky(), framed, Shadowing.RAYS, beam,
                                all, all);
                        final double once = timed(plain);
                        final double shaded = card.rays() ? timed(rayed) : Double.NaN;
                        final double unmirrored = card.rays() ? timed(() -> shadows.drawn(full, day.sky(), framed
                                .mirroring(false), Shadowing.RAYS, beam, all, all)) : Double.NaN;
                        if ("warming".equals(eye.name())) {
                            continue;
                        }
                        System.out.printf("%s, %s: %.2f ms plainly, %.2f ms with shadows by rays (%.2f with no"
                                + " mirrors); %s%n  %s%n",
                                eye.name(), when, once, shaded, unmirrored, card.memory().said(), land.said()
                                .replaceAll(": The Ao-Tai.*", ""));
                        if (pictures.isPresent()) {
                            (card.rays() ? rayed : plain).run();
                            ImageIO.write(new Picture(full.width(), full.pixels()).image(), "png", pictures.get()
                                    .resolve(eye.name() + "-" + when + ".png").toFile());
                        }
                    }
                }
                assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            }
        }
        assertTrue(eyes.size() == 4);
    }
}
