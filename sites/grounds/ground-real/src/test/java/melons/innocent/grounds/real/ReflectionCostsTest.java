package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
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
import com.example.fxsuite.vulkan.worked.Truly;
import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.WorksPlace;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What each way of having reflections would cost a frame, measured on Mount Everest with what is built today and
 * nothing of reflections made: the scene drawn once; drawn again whole, as a flat mirror's picture is; drawn six
 * times small, as a box of pictures round a point is; and with a ray asked from every point, as a ray along the
 * mirrored view would be. It says figures and holds nothing but that it ran. Passed over where the cache is empty.
 */
@Tag("slow")
class ReflectionCostsTest {

    private static final int WARMED = 15;
    private static final int TIMED = 60;

    private Camera looking(final Vec3 eye, final double yaw, final double fov) {
        final double round = Math.toRadians(yaw);
        return new Camera(eye, new Vec3(Math.cos(round), 0, -Math.sin(round)), new Vec3(0, 1, 0), new Vec3(
                Math.sin(round), 0, Math.cos(round)), fov, 10);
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

    @Test
    void whatEachWayOfReflectingWouldCostAFrameOnEverest() throws InterruptedException {
        final Elevation elevation = new Elevation();
        final Place where = new Place("everest");
        Assumptions.assumeTrue(elevation.has(where.southmost(), where.westmost()) && elevation.has(
                where.northmost(), where.eastmost()), "the elevation cache has not the files");
        final RealLand real = new Gathering(where).land(0);
        final double[] summit = real.heights().summit();
        final Vec3 eye = new Vec3(summit[0] - 600_000, summit[1] - 150_000, summit[2] - 600_000);
        final Daylight day = new Daylight();
        try (Card card = new Card(); Canvas full = card.canvas(1_920, 1_080); Canvas half = card.canvas(960, 540);
             Canvas face = card.canvas(512, 512)) {
            final Laid laid = new Laid().asking(card.rays());
            try (LandPlace land = new LandPlace(card, laid, real.land(), Optional.empty(), real.said());
                 Shaded shadows = new Shaded(card, laid, 4_096)) {
                final Camera camera = looking(eye, 45, 48);
                land.readied(camera);
                for (int waited = 0; !land.settled() && waited < 4_000; waited++) {
                    Thread.sleep(4);
                    land.readied(camera);
                }
                final Consumer<Pass> all = pass -> land.drawn(pass, camera);
                final Framed framed = new Framed(laid, camera, day.light());
                final Runnable once = () -> full.drawn(day.sky(), framed.filling(16.0 / 9), all);
                final double base = timed(once);
                final double mirrored = timed(() -> {
                    full.drawn(day.sky(), framed.filling(16.0 / 9), all);
                    once.run();
                });
                final double empty = timed(() -> {
                    half.drawn(day.sky(), framed.filling(16.0 / 9), pass -> { });
                    once.run();
                });
                final double halved = timed(() -> {
                    half.drawn(day.sky(), framed.filling(16.0 / 9), all);
                    once.run();
                });
                final double boxed = timed(() -> {
                    for (int side = 0; side < 6; side++) {
                        final Camera round = side < 4 ? looking(eye, side * 90, 90) : new Camera(eye, new Vec3(1, 0,
                                0), new Vec3(0, 0, side == 4 ? -1 : 1), new Vec3(0, side == 4 ? 1 : -1, 0), 90, 10);
                        face.drawn(day.sky(), new Framed(laid, round, day.light()).filling(1), pass -> land.drawn(
                                pass, round));
                    }
                    once.run();
                });
                final Beam beam = new Beam(new Vec3(eye.x(), 0, eye.z()), day.light().sunTowards(), 12_000, 12_000);
                final double rayed = card.rays() ? timed(() -> shadows.drawn(full, day.sky(), framed, Shadowing.RAYS,
                        beam, all, all)) : Double.NaN;
                System.out.printf("reflections, on Everest at 1920 by 1080, %s%n", land.said().replaceAll(
                        ".*drawn as", "drawn as").replaceAll("; \\d+ blocks made.*", ""));
                System.out.printf("  the scene once: %.2f ms%n", base);
                System.out.printf("  and a second picture with nothing drawn in it: %.2f ms (+%.2f)%n", empty,
                        empty - base);
                System.out.printf("  and again whole, a flat mirror: %.2f ms (+%.2f)%n", mirrored, mirrored - base);
                System.out.printf("  and again at half size each way: %.2f ms (+%.2f)%n", halved, halved - base);
                System.out.printf("  and six times at 512, a box of pictures: %.2f ms (+%.2f)%n", boxed, boxed - base);
                System.out.printf("  with a ray from every point, gathered each frame: %.2f ms (+%.2f)%n", rayed,
                        rayed - base);
                brightened(card, full, laid, camera, all, framed, day, base);
                assertTrue(base > 0);
            }
        }
    }

    /**
     * What true brightness costs a frame: a picture with nothing drawn in it, and the scene once, each drawn on a
     * wide picture and brought onto {@code full} by the last look, with no glow and with glow; against the same as
     * brightness always was. The first difference is what the wide picture and the last look cost, and no more.
     */
    private void brightened(final Card card, final Canvas full, final Laid laid, final Camera camera,
                            final Consumer<Pass> all, final Framed framed, final Daylight day, final double base) {
        try (Developing developing = new Developing(card)) {
            final Daylight truly = new Truly().set(60, 232, false);
            final Framed bright = new Framed(laid, camera, truly.light()).brightened(true);
            final Consumer<Pass> none = pass -> { };
            final double plainly = timed(() -> full.drawn(day.sky(), framed.filling(16.0 / 9), none));
            developing.told(full, new Asked.Brightness(true, true, 0, 0), truly.light());
            final double empty = timed(() -> full.drawn(truly.sky(), bright.filling(16.0 / 9), none));
            final double wide = timed(() -> full.drawn(truly.sky(), bright.filling(16.0 / 9), all));
            developing.told(full, new Asked.Brightness(true, true, 0, 0.02), truly.light());
            final double emptyGlowing = timed(() -> full.drawn(truly.sky(), bright.filling(16.0 / 9), none));
            final double glowing = timed(() -> full.drawn(truly.sky(), bright.filling(16.0 / 9), all));
            developing.told(full, new Asked.Brightness(true, true, 0, 0.02, true), truly.light());
            final double following = timed(() -> full.drawn(truly.sky(), bright.filling(16.0 / 9), none));
            developing.told(full, new Asked.Brightness(), truly.light());
            System.out.printf("  nothing drawn: %.2f ms; on a wide picture %.2f ms (+%.2f); with glow %.2f ms"
                    + " (+%.2f)%n", plainly, empty, empty - plainly, emptyGlowing, emptyGlowing - plainly);
            System.out.printf("  nothing drawn, with glow and the exposure following the view: %.2f ms (+%.2f)%n",
                    following, following - plainly);
            System.out.printf("  the scene once on a wide picture: %.2f ms (+%.2f); with glow %.2f ms (+%.2f); %s%n",
                    wide, wide - base, glowing, glowing - base, card.memory().said());
        }
    }

    /**
     * What it costs that mirrors show what stands across from them, built as it is: the camp's glass tower filling
     * most of the picture, the frame drawn by rays with mirrors showing only the sky and the ground, and again with
     * them showing what a ray their way meets.
     */
    @Test
    void whatMirrorsThatShowWhatStandsCostAFrameBeforeTheCampsGlassTower() throws InterruptedException {
        final Elevation elevation = new Elevation();
        final Place where = new Place("everest");
        Assumptions.assumeTrue(elevation.has(where.southmost(), where.westmost()) && elevation.has(
                where.northmost(), where.eastmost()), "the elevation cache has not the files");
        final RealLand real = new Gathering(where).land(0);
        final Composed composed = new Composed(new Camp(real).sited());
        final InScene setting = new InScene(composed.scene(), false);
        final Vec3 eye = new Vec3(-667_200, 231_600, 174_000);
        final Daylight day = new Daylight();
        try (Card card = new Card(); Canvas full = card.canvas(1_920, 1_080)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid laid = new Laid().asking(true);
            try (WorksPlace place = new WorksPlace(card, laid, composed, setting, Optional.empty(), Optional.of(
                    real.said())); Shaded shadows = new Shaded(card, laid, 4_096)) {
                final Camera camera = looking(eye, 0, 48);
                place.readied(camera);
                for (int waited = 0; !place.settled() && waited < 4_000; waited++) {
                    Thread.sleep(4);
                    place.readied(camera);
                }
                final Consumer<Pass> all = pass -> {
                    place.drawn(pass, camera);
                    place.seenThrough(pass, camera);
                };
                final Framed framed = new Framed(laid, camera, day.light());
                final Beam beam = new Beam(new Vec3(eye.x(), 0, eye.z()), day.light().sunTowards(), 12_000, 12_000);
                final Runnable without = () -> shadows.drawn(full, day.sky(), framed.mirroring(false),
                        Shadowing.RAYS, beam, all, all);
                final Runnable with = () -> shadows.drawn(full, day.sky(), framed.mirroring(true), Shadowing.RAYS,
                        beam, all, all);
                timed(without);
                System.out.printf("mirrors, before the camp's glass tower at 1920 by 1080, by rays%n");
                double plain = 0;
                // turn about, so that neither is always the one measured while the card is still warming
                for (int turn = 0; turn < 3; turn++) {
                    plain = timed(without);
                    final double mirrored = timed(with);
                    System.out.printf("  showing the sky and the ground only %.2f ms, what stands across %.2f ms"
                            + " (+%.2f)%n", plain, mirrored, mirrored - plain);
                }
                assertTrue(plain > 0);
            }
        }
    }
}
