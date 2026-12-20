package melons.innocent.demos.aotai.road;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Earthly;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Stretch;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A variant of the ridge's base is the ridge as it was but where a section of the road lies, from what it is made of to
 * the scene that is walked in; and where one lies it is the road, its groundwork, or the land as they leave it. Passed
 * over where the elevation files have not been fetched.
 */
class AoTaiRoadBaseTest {

    @Test
    void itIsTheRidgeAsItWasButWhereTheRoadLies() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        final Base ridge = new AoTaiBase().base();
        final Base road = new AoTaiRoadBase(ridge).base();
        assertNotEquals(ridge.title(), road.title());
        assertSame(ridge.natural(), road.natural());
        assertEquals(ridge.kinds(), road.kinds());
        assertEquals(ridge.composed(), road.composed());
        final Sited was = sited(ridge);
        final Composed composed = new Composed(road);
        final Sited is = composed.sited();
        assertEquals(was.plots(), is.plots());
        assertEquals(was.land().tiles(), is.land().tiles());
        for (double across = -3_100_000; across <= 3_100_000; across += 77_000) {
            for (double along = -1_500_000; along <= 1_500_000; along += 77_000) {
                assertEquals(was.relief().high(across, along), is.relief().high(across, along));
            }
        }
        composed.stretches().forEach(stretch -> walked(composed, stretch));
    }

    /** That what is stood on by one of its groundworks is what is answered there, that asked before the land. */
    private void walked(final Composed composed, final Stretch road) {
        final Scene scene = composed.scene();
        final Underneath all = new Underneath(new InScene(scene, false), -1e6);
        Changes without = scene.changes();
        for (final Stretch one : composed.stretches()) {
            without = without.gone(one.laid().getFirst().name());
        }
        final InScene unpaved = new InScene(without.scene(), false);
        final Underneath bare = new Underneath(unpaved, -1e6);
        final Earthly earthly = composed.earthly();
        final Random chance = new Random(4);
        int on = 0;
        for (int k = 0; k < 5_600; k++) {
            // length by length along it: the box round all of it is mostly mountain
            final Bounds round = road.dug().get(k % road.dug().size()).round();
            final double x = round.least().across() - 500 + chance.nextDouble() * (round.most().across() - round.least()
                    .across() + 1_000);
            final double z = round.least().along() - 500 + chance.nextDouble() * (round.most().along() - round.least()
                    .along() + 1_000);
            final double top = bare.under(x, z);
            assertTrue(earthly.at(new Spot(x, top - 1, z)).solid(), "ground just under what is stood on");
            if (earthly.at(new Spot(x, top + 1, z)).solid()) {
                // within the side of a pier, which leans too little to be stood on: whoever walks is kept out of it
                assertFalse(unpaved.barring(unpaved.figure(new Spot(x, top + 12, z))).isEmpty(), "nothing over it");
                continue;
            }
            final double over = all.under(x, z) - top;
            // none, or the road 20 cm over it, or that and the kerb or the barrier along it
            assertTrue(Math.abs(over) < 0.1 || over > 18.5 && over < 115, "the road over it or none: " + over);
            on += Math.abs(over - 20) < 1.5 ? 1 : 0;
        }
        assertTrue(on > 400, "and it was looked at on the road: " + on);
    }

    private Sited sited(final Base base) {
        return new Sited(base.natural(), base.kinds(), base.composed(), base.lettings());
    }
}
