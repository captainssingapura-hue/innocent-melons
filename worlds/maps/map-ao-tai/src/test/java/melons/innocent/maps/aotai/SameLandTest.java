package melons.innocent.maps.aotai;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.demos.aotai.AoTaiLakes;
import melons.innocent.grounds.real.Lake;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import melons.innocent.maps.land.Peaks;
import melons.innocent.maps.land.Profile;
import melons.innocent.maps.land.Spot;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The map and the walk have one land: whoever stands on it in the walk stands as high as the map says; its highest
 * named peak is where it is known to be, and its crest goes by the others. Passed over where the elevation files have
 * not been fetched.
 */
@Tag("slow")
class SameLandTest {

    private AoTai ridge() throws IOException {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        boolean had = false;
        if (Files.isDirectory(cache)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(cache, "*N3[34]_00_E107*.tif")) {
                int count = 0;
                for (final Path file : files) {
                    count += Files.isRegularFile(file) ? 1 : 0;
                }
                had = count == 2;
            }
        }
        Assumptions.assumeTrue(had, "the elevation cache has not the files");
        return new AoTai();
    }

    @Test
    void underTheWaterOfEachOfItsLakesItsBedGoesDownAsDeepAsItIsSaid() throws IOException {
        final AoTai ridge = ridge();
        final Base base = ridge.chart().base();
        final double over = base.called().datum();
        final Underneath walked = new Underneath(new InScene(new Sited(base.natural(), base.kinds(), base.composed())
                .scene(), false), -100_000);
        assertEquals(3, new AoTaiLakes().all().size(), "大爷海, 二爷海 and 玉皇池");
        for (final Lake lake : new AoTaiLakes().all()) {
            final var middle = ridge.map().point(lake.north(), lake.east());
            final double bed = (lake.surface() - lake.deepest()) * 100;
            // the elevation data has the top of its water there; the walk stands on its bed
            assertEquals(bed, base.natural().high(middle.x() * 100, middle.z() * 100) + over, 1, lake.name());
            assertEquals(bed, walked.under(middle.x() * 100, middle.z() * 100) + over, 50, lake.name());
        }
    }

    @Test
    void whoeverStandsOnItInTheWalkStandsAsHighAsTheMapSays() throws IOException {
        final Base base = ridge().chart().base();
        final Underneath walked = new Underneath(new InScene(new Sited(base.natural(), base.kinds(), base.composed())
                .scene(), false), -100_000);
        // at the land's own points: between them the walk's land is flat pieces and the map's is not quite
        final double apart = base.natural().apart();
        for (final int[] point : new int[][] {{0, 0}, {-377, -105}, {635, -53}, {-900, 400}, {812, -333}}) {
            final double across = point[0] * apart;
            final double along = point[1] * apart;
            assertEquals(walked.under(across, along), base.natural().high(across, along), 1);
        }
    }

    @Test
    void itsHighestNamedPeakIsBaxiantai() throws IOException {
        final AoTai ridge = ridge();
        final Peaks peaks = ridge.peaks();
        Assumptions.assumeTrue(!peaks.named().isEmpty(), "the peaks' names have not been fetched");
        final Spot highest = peaks.named().getFirst();
        assertEquals("拔仙台", highest.name());
        final Place place = ridge.map().real().place();
        assertEquals(33.955, place.north(highest.z()), 0.01);
        assertEquals(107.765, place.east(highest.x()), 0.012);
        final double most = ridge.map().real().heights().most();
        assertTrue(Math.abs(most - highest.metres().orElseThrow()) < 60, "the land's highest: " + most);
    }

    @Test
    void itsCrestGoesByThePeaksOfTheWalkInTheirOrder() throws IOException {
        final AoTai ridge = ridge();
        final Peaks peaks = ridge.peaks();
        Assumptions.assumeTrue(!peaks.named().isEmpty(), "the peaks' names have not been fetched");
        final List<String> passed = ridge.crest().passed().stream().map(Profile.Passed::name).toList();
        final List<String> known = List.of("鳌山", "荞麦梁", "飞机梁", "金字塔", "塔1", "塔2", "塔3", "太白梁", "三官殿峰", "拔仙台");
        assertEquals(known, passed.stream().filter(known::contains).toList());
    }
}
