package melons.innocent.maps.aotai.road;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.Plan;
import melons.innocent.maps.land.Profile;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The rough plan keeps to what is asked: no slope over 5%, no more than 100 m over the crest, its ends on the land. */
class RoughLevelsTest {

    private final RoughLevels levels = new RoughLevels();
    private final Plan plan = levels.plan();

    @Test
    void itIsNowhereSteeperThanFivePercent() {
        for (int k = 1; k < plan.levels().size(); k++) {
            final double slope = plan.turns(k) > 0 ? levels.spiral().slope() : Math.abs(plan.slope(k));
            assertTrue(slope <= 0.05 + 1e-9, "to " + plan.levels().get(k) + ": " + slope);
        }
    }

    @Test
    void itIsNoMoreThanAHundredMetresOverTheCrestAndOnItAtItsEnds() throws IOException {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        int had = 0;
        if (Files.isDirectory(cache)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(cache, "*N3[34]_00_E107*.tif")) {
                for (final Path file : files) {
                    had += Files.isRegularFile(file) ? 1 : 0;
                }
            }
        }
        Assumptions.assumeTrue(had == 2, "the elevation cache has not the files");
        final Profile crest = new AoTai().crest();
        for (final Profile.Stop stop : crest.stops()) {
            plan.metres(stop.gone()).ifPresent(metres -> assertTrue(metres - stop.metres() <= 100, "over by "
                    + (metres - stop.metres()) + " m, " + stop.gone() + " m along"));
        }
        for (final Plan.Level level : plan.levels()) {
            assertTrue(level.metres() - crest.at(level.gone()).metres() <= 100, "over at " + level);
        }
        for (final Plan.Level end : new Plan.Level[] {plan.levels().getFirst(), plan.levels().getLast()}) {
            assertEquals(crest.at(end.gone()).metres(), end.metres(), 12, "at " + end);
        }
    }
}
