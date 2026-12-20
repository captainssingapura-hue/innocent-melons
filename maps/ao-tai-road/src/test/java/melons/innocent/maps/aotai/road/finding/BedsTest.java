package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.roads.LaidRoad;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Fitted;
import melons.innocent.grounds.works.under.FittedBridge;
import melons.innocent.grounds.works.under.Matching;
import melons.innocent.grounds.works.under.Part;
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
        final double datum = ridge.called().datum();
        for (final LaidRoad road : new RidgeGroundworks().laid(datum)) {
            final Part part = road.work().supports().getFirst();
            switch (road.work()) {
                case Earthwork work -> {
                    assertEquals(List.of(), new Fitted(work, road.undersides(), ridge.natural(), datum).problems());
                    assertEquals(new Beds().found(ridge, part), work);
                }
                case Bridge bridge -> {
                    assertEquals(List.of(), new FittedBridge(bridge, road.undersides(), ridge.natural(), datum)
                            .problems());
                    assertEquals(new Beds().bridged(ridge, part), bridge);
                }
            }
        }
    }

    @Test
    void theyMatchTheRoadAndWhatIsNotSupportedYetIsSaid() {
        final Matching matching = new RidgeGroundworks().matching();
        assertEquals(List.of(), matching.problems());
        final double missing = matching.missing().stream().mapToDouble(part -> part.to() - part.from()).sum();
        final double supported = matching.works().stream().flatMap(work -> work.supports().stream()).mapToDouble(
                part -> part.to() - part.from()).sum();
        assertEquals(matching.built().values().stream().mapToDouble(Double::doubleValue).sum(), missing + supported,
                0.01);
    }
}
