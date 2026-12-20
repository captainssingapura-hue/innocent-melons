package melons.innocent.demos.everest;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.grounds.works.Shown;
import melons.innocent.grounds.works.WorksPlace;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the camp's street costs a frame by night, with no window: before the fast-food row at 1,920 by 1,080, by rays,
 * with mirrors showing only the sky and the ground and with them showing what stands; and how long the place takes
 * to make; and the same with true brightness, its glow at two percent. It says figures and holds nothing but that it
 * ran. Passed over where the elevation cache is empty, and run only when {@code -Dbench.measure=true} asks.
 */
@EnabledIfSystemProperty(named = "bench.measure", matches = "true")
class StreetMeasuredOnTheCardTest {

    private static final int WARMED = 15;
    private static final int TIMED = 60;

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
    void theStreetByNightBeforeTheFastFoodRowIsMeasured() throws InterruptedException {
        Assumptions.assumeTrue(new Cached().has(), "the elevation cache has not the files");
        final Street street = new Street();
        final Shown shown = new Shown(street.sited());
        final InScene setting = new InScene(shown.scenes().get(shown.first()), false);
        final Vec3 eye = new Vec3(-668_600, 231_650, 190_300);
        final Daylight night = new Daylight().night();
        try (Card card = new Card(); Canvas full = card.canvas(1_920, 1_080)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid laid = new Laid().asking(true);
            final long making = System.nanoTime();
            try (WorksPlace place = new WorksPlace(card, laid, shown, setting, Optional.empty(), Optional.of(
                    street.built().camp().real().said())); Shaded shadows = new Shaded(card, laid, 4_096);
                 Developing developing = new Developing(card)) {
                final Camera camera = new Camera(eye, new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1), 48,
                        10);
                place.readied(camera);
                for (int waited = 0; !place.settled() && waited < 4_000; waited++) {
                    Thread.sleep(4);
                    place.readied(camera);
                }
                final double made = (System.nanoTime() - making) / 1e6;
                final Consumer<Pass> all = pass -> {
                    place.drawn(pass, camera);
                    place.seenThrough(pass, camera);
                };
                final Framed framed = new Framed(laid, camera, night.light());
                final Beam beam = new Beam(new Vec3(eye.x(), 0, eye.z()), night.light().sunTowards(), 12_000,
                        12_000);
                final Runnable without = () -> shadows.drawn(full, night.sky(), framed.mirroring(false),
                        Shadowing.RAYS, beam, all, all);
                final Runnable with = () -> shadows.drawn(full, night.sky(), framed.mirroring(true),
                        Shadowing.RAYS, beam, all, all);
                final Daylight truly = new Truly().set(40, 0, true);
                final Framed bright = new Framed(laid, camera, truly.light()).brightened(true);
                final Runnable brightly = () -> {
                    developing.told(full, new Asked.Brightness(true, true, 0, 0.02), truly.light());
                    shadows.drawn(full, truly.sky(), bright, Shadowing.RAYS, beam, all, all);
                    developing.told(full, new Asked.Brightness(), truly.light());
                };
                timed(without);
                final List<com.example.fxsuite.vulkan.shade.Lamp> lights = place.lights();
                final long laying = System.nanoTime();
                final float[] packed = new com.example.fxsuite.vulkan.shade.Lamping(lights).packed();
                final double laidOut = (System.nanoTime() - laying) / 1e6;
                final Daylight day = new Truly().set(40, 180, false);
                final Framed noon = new Framed(laid, camera, day.light()).brightened(true);
                try (com.example.fxsuite.vulkan.device.Lamps lamps = card.lamps()) {
                    final long putting = System.nanoTime();
                    lamps.filled(packed);
                    final double put = (System.nanoTime() - putting) / 1e6;
                    System.out.printf("STREET %d lights, laid out in %.2f ms and put on the card in %.2f ms, %d"
                            + " numbers%n", lights.size(), laidOut, put, packed.length);
                    for (int turn = 0; turn < 3; turn++) {
                        final double glowing = timed(lit(full, developing, shadows, beam, all, bright, truly,
                                Optional.empty(), Lighting.GLOW));
                        final double nearest = timed(lit(full, developing, shadows, beam, all, bright, truly,
                                Optional.of(lamps), Lighting.NEAREST));
                        final double rays = timed(lit(full, developing, shadows, beam, all, bright, truly,
                                Optional.of(lamps), Lighting.RAYS));
                        final double dayGlow = timed(lit(full, developing, shadows, beam, all, noon, day,
                                Optional.empty(), Lighting.GLOW));
                        final double dayNearest = timed(lit(full, developing, shadows, beam, all, noon, day,
                                Optional.of(lamps), Lighting.NEAREST));
                        System.out.printf("STREET lights by night: glow alone %.2f ms, the nearest %.2f ms (+%.2f),"
                                + " by rays once %.2f ms (+%.2f); by day: glow alone %.2f ms, the nearest %.2f ms"
                                + " (+%.2f); %s%n", glowing, nearest, nearest - glowing, rays, rays - glowing,
                                dayGlow, dayNearest, dayNearest - dayGlow, card.memory().said());
                    }
                }
                for (int turn = 0; turn < 3; turn++) {
                    final double plain = timed(without);
                    final double mirrored = timed(with);
                    final double brightened = timed(brightly);
                    System.out.printf("STREET made %.0f ms; by night, mirrors showing the sky only %.2f ms, what"
                            + " stands %.2f ms (+%.2f); %s%n", made, plain, mirrored, mirrored - plain,
                            card.memory().said());
                    System.out.printf("STREET with true brightness and glow %.2f ms (+%.2f)%n", brightened,
                            brightened - mirrored);
                }
                assertTrue(made > 0);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** A frame of true brightness lit by lights as {@code way} says, the place's lights {@code lamps}. */
    private Runnable lit(final Canvas full, final Developing developing, final Shaded shadows, final Beam beam,
                         final Consumer<Pass> all, final Framed framed, final Daylight light,
                         final Optional<com.example.fxsuite.vulkan.device.Lamps> lamps, final Lighting way) {
        return () -> {
            developing.told(full, new Asked.Brightness(true, true, 0, 0.02), light.light());
            full.lit(lamps);
            shadows.drawn(full, light.sky(), framed.lamped(new Framed.Lamped(way, 0, 1, 0)), Shadowing.RAYS, beam,
                    all, all);
            full.lit(Optional.empty());
            developing.told(full, new Asked.Brightness(), light.light());
        };
    }
}
