package melons.innocent.demos.aotai.road;

import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Saying;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * All on the ridge with its road says what it is made of, and it is what is seen there. Passed over where the elevation
 * files have not been fetched.
 */
@Tag("slow")
class AoTaiRoadSaysTest {

    @Test
    void nothingThatIsStoodOnSaysNothingAndWhatIsSaidIsWhatIsSeen() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        final Saying saying = new Saying(new Composed(new AoTaiRoadBase().base()));
        assertEquals(List.of(), saying.nothing());
        assertEquals(List.of(), saying.otherwise(2_000));
    }
}
