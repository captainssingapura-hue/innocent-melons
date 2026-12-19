package melons.innocent.demos.aotai.road;

import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * A variant of the ridge's base with nothing added is the ridge as it was, from what it is made of to the scene that
 * is walked in. Passed over where the elevation files have not been fetched.
 */
class AoTaiRoadBaseTest {

    @Test
    void withNothingAddedItIsTheRidgeAsItWas() {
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
        assertEquals(ridge.start(), road.start());
        final Sited was = sited(ridge);
        final Sited is = sited(road);
        assertEquals(was.plots(), is.plots());
        assertEquals(was.land().tiles(), is.land().tiles());
        for (double across = -3_100_000; across <= 3_100_000; across += 77_000) {
            for (double along = -1_500_000; along <= 1_500_000; along += 77_000) {
                assertEquals(was.relief().high(across, along), is.relief().high(across, along));
            }
        }
    }

    private Sited sited(final Base base) {
        return new Sited(base.natural(), base.kinds(), base.composed(), base.lettings());
    }
}
