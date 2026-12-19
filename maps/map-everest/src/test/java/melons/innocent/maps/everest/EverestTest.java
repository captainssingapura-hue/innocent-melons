package melons.innocent.maps.everest;

import melons.innocent.demos.everest.OnEverest;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import melons.innocent.maps.land.Spot;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Another place's map, of the same making: what is built in the walk is on it, and its highest peak is where Everest
 * is. Passed over where the elevation files have not been fetched.
 */
class EverestTest {

    private Everest everest() throws IOException {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        int had = 0;
        if (Files.isDirectory(cache)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(cache, "*N2[78]_00_E08[67]*.tif")) {
                for (final Path file : files) {
                    had += Files.isRegularFile(file) ? 1 : 0;
                }
            }
        }
        Assumptions.assumeTrue(had == 4, "the elevation cache has not the files");
        return new Everest();
    }

    @Test
    void whatIsBuiltInTheWalkIsOnTheMap() throws IOException {
        final Everest everest = everest();
        final Base base = everest.chart().base();
        final List<Sited.Asked> walked = new OnEverest(everest.map().real(), new Tower()).composed();
        assertEquals(walked.stream().map(Sited.Asked::said).toList(), base.composed().stream().map(Sited.Asked::said)
                .toList());
        assertEquals(walked.getFirst().across(), base.composed().getFirst().across(), 1e-6);
        assertEquals(walked.getFirst().along(), base.composed().getFirst().along(), 1e-6);
    }

    @Test
    void itsHighestPeakIsWhereEverestIs() throws IOException {
        final Everest everest = everest();
        final List<Spot> named = everest.map().signed().named();
        Assumptions.assumeTrue(!named.isEmpty(), "the peaks' names have not been fetched");
        assertEquals(8_849, named.getFirst().metres().orElseThrow(), 5);
        assertEquals(27.9881, everest.map().real().place().north(named.getFirst().z()), 0.003);
        assertEquals(86.9250, everest.map().real().place().east(named.getFirst().x()), 0.003);
    }
}
