package melons.innocent.towers.walk;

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
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What four hundred towers cost on the card, with no window: how long their place takes to make, a frame at 1,920 by
 * 1,080 by rays with mirrors showing what stands, how long gathering what stands for rays takes, and the card's
 * memory. It says figures and holds nothing but that it ran and the validation layer was silent.
 */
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
                    4_096); Standing standing = card.standing()) {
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
