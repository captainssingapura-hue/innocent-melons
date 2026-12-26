package melons.innocent.demos.aotai.road;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.driving.guidance.Finder;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.guidance.Spot;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Whether who stands on the road as it is laid is found on it as it is specified. */
class RoadWindowTest {

    private static final double APART = 500;
    private static final int EVERY = 60;

    @Test
    void whoStandsOnTheRoadIsFoundInTheLaneTheyStandIn() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_N33_00_E107_00_DEM.tif")),
                "the elevation cache has not the file");
        final Base base = new AoTaiRoadBase().base();
        final double datum = base.called().datum();
        final Underneath under = new Underneath(new InScene(new Composed(base).scene(), false), -1e6);
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        final Finder finder = new Finder(map);
        map.works().forEach((name, works) -> {
            for (final Way way : works.ways()) {
                final List<Pose> lane = works.path(way, APART);
                for (int k = EVERY / 2; k + 1 < lane.size(); k += EVERY) {
                    final Pose at = lane.get(k);
                    final double yaw = Math.toDegrees(Math.atan2(lane.get(k + 1).x() - at.x(), lane.get(k + 1).z()
                            - at.z()));
                    // a little over the road, as feet are, and on whichever turn of a ramp that is
                    final double on = under.under(at.x(), at.z(), at.up() - datum + 100) + datum;
                    final Spot spot = finder.spot(new Fix(at.x(), at.z(), on, yaw)).orElseThrow(() ->
                            new AssertionError(name + " at " + at + ": what is there is at " + on));
                    assertEquals(name, spot.section());
                    assertEquals(way, spot.way());
                }
            }
        });
    }
}
