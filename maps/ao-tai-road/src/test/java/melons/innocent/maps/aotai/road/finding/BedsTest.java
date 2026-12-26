package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Fitted;
import melons.innocent.grounds.works.under.FittedBox;
import melons.innocent.grounds.works.under.FittedBridge;
import melons.innocent.grounds.works.under.FittedRound;
import melons.innocent.grounds.works.under.FittedTower;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Matching;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.PiersClear;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Every groundwork that is written down fits its section and the ridge, and is what is found there still. Passed over
 * where the elevation files have not been fetched.
 */
@Tag("slow")
class BedsTest {

    /** A land that is level. */
    private record Plateau() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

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
        final PiersClear clear = new PiersClear(new MapWorks(new RidgeRoads().map()));
        final Beds beds = new Beds();
        new RidgeGroundworks().laid(datum).parallelStream().forEach(road -> {
            final Part part = road.work().supports().getFirst();
            switch (road.work()) {
                case Earthwork work -> {
                    assertEquals(List.of(), new Fitted(work, road.undersides(), ridge.natural(), datum).problems());
                    assertEquals(beds.found(ridge, part), work);
                }
                case Formation none -> throw new AssertionError("there is no junction on the ridge: " + none);
                case BoxTunnel box -> {
                    assertEquals(List.of(), new FittedBox(box, road.undersides(), ridge.natural(), datum).problems());
                    assertEquals(beds.boxed(ridge, part, box.behind()), box);
                }
                case RoundTunnel round -> {
                    assertEquals(List.of(), new FittedRound(round, road.undersides(), ridge.natural(), datum)
                            .problems());
                    assertEquals(beds.rounded(part), round);
                }
                case SpiralTower tower -> {
                    final FittedTower fitted = new FittedTower(tower, road.undersides(), ridge.natural(), datum);
                    assertEquals(List.of(), fitted.problems());
                    assertEquals(List.of(), clear.problems(fitted.columns()));
                    final int ramp = Integer.parseInt(tower.name().replaceAll("\\D", ""));
                    assertEquals(new Towers().found(ridge, ramp), tower);
                }
                case Bridge bridge -> {
                    final FittedBridge fitted = new FittedBridge(bridge, road.undersides(), ridge.natural(), datum);
                    assertEquals(List.of(), fitted.problems());
                    assertEquals(List.of(), clear.problems(fitted.piers()));
                    assertEquals(beds.bridged(ridge, part), bridge);
                }
            }
        });
    }

    @Test
    void aPierOnAnotherRoadIsFound() {
        // the road off the third winding road goes over that one's second leg at once
        final Bridge bridge = new Bridge("on the road under it", List.of(new Part("Eastbound 4", 0, 120)), 0.3,
                new Bridge.Girder(3, 3), List.of(new Bridge.Pier(62, 3, 3, 90)), new Sides.Side(1, 1));
        final List<Strip> under = new RidgeGroundworks().laid(bridge, 0).undersides();
        final Relief none = new Relief(new Plateau(), 100_000, 100_000, 100_000, 1_000);
        final List<String> problems = new PiersClear(new MapWorks(new RidgeRoads().map())).problems(new FittedBridge(
                bridge, under, none, 0).piers());
        assertEquals(1, problems.size());
    }

    @Test
    void theyMatchTheRoadAndAllOfItIsSupported() {
        final Matching matching = new RidgeGroundworks().matching();
        assertEquals(List.of(), matching.problems());
        assertEquals(List.of(), matching.missing());
    }
}
