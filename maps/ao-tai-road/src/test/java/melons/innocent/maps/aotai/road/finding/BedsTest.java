package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.roads.Bed;
import melons.innocent.grounds.roads.BedText;
import melons.innocent.grounds.roads.Bedded;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every groundwork that is written down fits its section and the ridge, and is what is found there still. Passed over
 * where the elevation files have not been fetched.
 */
class BedsTest {

    @Test
    void everyGroundworkFitsItsSectionAndTheRidgeAndIsFoundAgain() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        final Base ridge = new AoTai().chart().base();
        final RidgeGroundworks works = new RidgeGroundworks();
        for (final RidgeGroundworks.Under under : works.all()) {
            final Bed bed = works.bed(under);
            assertEquals(List.of(), new Bedded(works.section(under, bed.name()), bed, ridge.natural(), ridge.called()
                    .datum()).problems());
            assertEquals(new BedText().read(new Beds().text(under, bed.name())), bed);
        }
    }
}
