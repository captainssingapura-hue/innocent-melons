package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Lamps;
import com.example.fxsuite.vulkan.render.Lighting;
import com.example.fxsuite.vulkan.shade.Lamping;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Standing;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Truly;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What four hundred towers cost on the card, with no window: how long their place takes to make, a frame at 1,920 by
 * 1,080 by rays with mirrors showing what stands, how long gathering what stands for rays takes, and the card's
 * memory; and the same frame with true brightness, its glow at two percent. It says figures and holds nothing but that
 * it ran and the validation layer was silent. Run only when {@code -Dbench.measure=true} asks.
 */
@EnabledIfSystemProperty(named = "bench.measure", matches = "true")
class ManyTowersMeasuredOnTheCardTest {

    private static final int MANY = 400;
    private static final int WARMED = 10;
    private static final int TIMED = 30;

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
    void fourHundredTowersByRaysWithMirrorsAreMeasured() {
        final long resolving = System.nanoTime();
        final Stand stand = new Stand(MANY);
        final double resolved = (System.nanoTime() - resolving) / 1e6;
        final Daylight day = new Daylight();
        try (Card card = new Card(); Canvas full = card.canvas(1_920, 1_080)) {
            Assumptions.assumeTrue(card.rays(), "the card answers no rays");
            final Laid laid = new Laid().asking(true);
            final long making = System.nanoTime();
            try (TowersPlace place = new TowersPlace(card, laid, stand); Shaded shadows = new Shaded(card, laid,
                    4_096); Standing standing = card.standing(); Developing developing = new Developing(card)) {
                final double made = (System.nanoTime() - making) / 1e6;
                final Camera camera = new Orbit(new Vec3(0, 3_000, 30_000), 200, 10, 30_000).camera(48, 10);
                place.readied(camera);
                final Consumer<Pass> all = pass -> {
                    place.drawn(pass, camera);
                    place.seenThrough(pass, camera);
                };
                final Framed framed = new Framed(laid, camera, day.light());
                final Beam beam = new Beam(new Vec3(0, 0, 30_000), day.light().sunTowards(), 12_000, 12_000);
                final double plain = timed(() -> shadows.drawn(full, day.sky(), framed.mirroring(false),
                        Shadowing.RAYS, beam, all, all));
                final double mirrored = timed(() -> shadows.drawn(full, day.sky(), framed.mirroring(true),
                        Shadowing.RAYS, beam, all, all));
                final double gathered = timed(() -> standing.stood(all));
                final Daylight truly = new Truly().set(60, 232, false);
                final double bright = timed(() -> {
                    developing.told(full, new Asked.Brightness(true, true, 0, 0.02), truly.light());
                    shadows.drawn(full, truly.sky(), new Framed(laid, camera, truly.light()).brightened(true),
                            Shadowing.RAYS, beam, all, all);
                    developing.told(full, new Asked.Brightness(), truly.light());
                });
                final double same = timed(() -> shadows.drawn(full, truly.sky(), new Framed(laid, camera,
                        truly.light()), Shadowing.RAYS, beam, all, all));
                System.out.printf("MANY with true brightness and glow %.2f ms (+%.2f); its light as brightness always"
                        + " was %.2f ms%n", bright, bright - mirrored, same);
                // lit by the nearest of the lights the towers say, which are none
                try (Lamps lamps = card.lamps()) {
                    lamps.filled(new Lamping(place.lights()).packed());
                    final double nearest = timed(() -> {
                        developing.told(full, new Asked.Brightness(true, true, 0, 0.02), truly.light());
                        full.lit(java.util.Optional.of(lamps));
                        shadows.drawn(full, truly.sky(), new Framed(laid, camera, truly.light()).brightened(true)
                                .lamped(new Framed.Lamped(Lighting.NEAREST, 0, 1, 0)),
                                Shadowing.RAYS, beam, all, all);
                        full.lit(java.util.Optional.empty());
                        developing.told(full, new Asked.Brightness(), truly.light());
                    });
                    final double again = timed(() -> {
                        developing.told(full, new Asked.Brightness(true, true, 0, 0.02), truly.light());
                        shadows.drawn(full, truly.sky(), new Framed(laid, camera, truly.light()).brightened(true),
                                Shadowing.RAYS, beam, all, all);
                        developing.told(full, new Asked.Brightness(), truly.light());
                    });
                    System.out.printf("MANY %d lights, lit by the nearest %.2f ms, by glow alone %.2f ms (+%.2f)%n",
                            place.lights().size(), nearest, again, nearest - again);
                }
                final double wide = timed(() -> {
                    developing.told(full, new Asked.Brightness(true, true, 0, 0), day.light());
                    shadows.drawn(full, day.sky(), framed.mirroring(true), Shadowing.RAYS, beam, all, all);
                    developing.told(full, new Asked.Brightness(), day.light());
                });
                System.out.printf("MANY the same frame as it always was, on a wide picture and brought on: %.2f ms"
                        + " (+%.2f)%n", wide, wide - mirrored);
                System.out.printf("MANY %s; %d things stand for rays, %d groups answer%n", place.said(),
                        standing.count(), standing.entries());
                System.out.printf("MANY resolved %.0f ms, place made %.0f ms; a frame by rays %.2f ms, with mirrors"
                        + " %.2f ms; gathering for rays %.2f ms; %s%n", resolved, made, plain, mirrored, gathered,
                        card.memory().said());
                assertTrue(mirrored > 0);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
