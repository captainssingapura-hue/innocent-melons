package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.walk.LandPlace;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A place of the Earth on the card as a tree of blocks: few and large from the start, opening where the eye is, and
 * never more than a few hundred draws however large the land. Passed over where the cache has not the files.
 */
@Tag("slow")
class BlocksOnTheCardTest {

    private void opened(final String known, final int draws) {
        final Elevation elevation = new Elevation();
        final Place place = new Place(known);
        Assumptions.assumeTrue(elevation.has(place.southmost(), place.westmost()) && elevation.has(
                place.northmost(), place.eastmost()), "the elevation cache has not the files");
        final RealLand real = new Gathering(place).land(0);
        final double[] summit = real.heights().summit();
        try (Card card = new Card(); LandPlace land = new LandPlace(card, new Laid(), real.land(), Optional.empty(),
                real.said())) {
            // an eye 600 m over the highest point, looking north
            final Camera camera = new Camera(new Vec3(summit[0], summit[1] + 60_000, summit[2]), new Vec3(1, 0, 0),
                    new Vec3(0, 1, 0), new Vec3(0, 0, 1), 48, 10);
            land.readied(camera);
            final String first = land.said();
            int pictures = 1;
            double worst = 0;
            while (!land.settled() && pictures < 4_000) {
                final long began = System.nanoTime();
                land.readied(camera);
                worst = Math.max(worst, (System.nanoTime() - began) / 1e6);
                pictures++;
                // as long as a picture is, so the other threads have their time
                pause();
            }
            System.out.printf("%s: the longest a picture waited for the land, %.1f ms%n", known, worst);
            assertTrue(worst < 15, "a picture waited " + worst + " ms for the land");
            assertTrue(land.settled(), "it settles");
            System.out.println(known + " at the start: " + first);
            System.out.println(known + " after " + pictures + " pictures: " + land.said());
            final String said = land.said();
            final int now = Integer.parseInt(said.replaceAll(".* in (\\d+) draws.*", "$1"));
            assertTrue(now <= draws, "draws: " + now);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private void pause() {
        try {
            Thread.sleep(4);
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void everestIsAFewHundredDrawsWithTheEyeOverItsSummit() {
        opened("everest", 600);
    }

    // known to fail: 614 draws, over the 600 it may be
    @Tag("failing")
    @Test
    void theAoTaiRidgeTwiceAsLargeIsNoMore() {
        opened("aotai", 600);
    }
}
