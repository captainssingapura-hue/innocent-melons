package melons.innocent.demos.minimap;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The mini map on the card with no window: pictured from high over it, from its village and from its far end, into
 * {@code target/card}. Its bakes are kept in a folder of the test's own. Passed over where the data is not in the
 * cache.
 */
@Tag("slow")
class MiniMapOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";

    @Test
    void theWholeMapIsDrawnItsRoofsLaidNearByAndBakedFarOff(@TempDir final Path kept) throws IOException {
        final Place valley = new ValleyBase().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
        final String before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
        try (MiniMapSeen seen = new MiniMapSeen(); Canvas canvas = seen.card().canvas(960, 540)) {
            final int roofs = roofs(seen, "roofs, ");
            pictured(seen, canvas, seen.camera(100, -900, 600, -5, -32), "mini-map-from-600-m");
            pictured(seen, canvas, seen.camera(980, 300, 120, -103, -5), "mini-map-from-its-far-end");
            assertEquals(roofs, roofs(seen, " of them drawn baked"), "every roof is baked from its far end");
            pictured(seen, canvas, seen.camera(-240, 60, 1.7, 20, 3), "mini-map-its-yard");
            final int baked = roofs(seen, " of them drawn baked");
            assertTrue(baked > roofs - 40 && baked < roofs, "a few are laid from the village's yard: " + baked + " of "
                    + roofs);
            assertEquals(List.of(), seen.card().heard(), "the validation layer has nothing to say");
        } finally {
            if (before == null) {
                System.clearProperty(BAKED_DIR);
            } else {
                System.setProperty(BAKED_DIR, before);
            }
        }
    }

    /** The number the map's place says right before {@code words}. */
    private int roofs(final MiniMapSeen seen, final String words) {
        final String said = seen.place().said();
        final String until = said.substring(0, said.indexOf(words)).stripTrailing();
        return Integer.parseInt(until.substring(until.lastIndexOf(' ') + 1));
    }

    private void pictured(final MiniMapSeen seen, final Canvas canvas, final Camera from, final String name)
            throws IOException {
        seen.taken(canvas, from);
        final BufferedImage picture = new BufferedImage(canvas.width(), canvas.height(), BufferedImage.TYPE_INT_RGB);
        picture.setRGB(0, 0, canvas.width(), canvas.height(), canvas.pixels(), 0, canvas.width());
        final Path to = Path.of("target", "card", name + ".png");
        Files.createDirectories(to.getParent());
        ImageIO.write(picture, "png", to.toFile());
    }
}
