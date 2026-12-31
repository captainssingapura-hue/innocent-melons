package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Roads, airfields, circuits and plantations as the map answers them, and what is where each of them lies. */
class MappedWaysTest {

    private final Place place = new Place("somewhere", 10, 20, 2_000, 2_000, new Covering(9_999, 9_999, 0));

    /** A thing the map answers, its points so many metres east and north of the place's middle. */
    private String thing(final String tags, final double... points) {
        final StringBuilder said = new StringBuilder("{\"type\":\"way\",\"id\":7,\"geometry\":[");
        for (int at = 0; at < points.length; at += 2) {
            said.append(at == 0 ? "" : ",").append("{\"lat\":").append(place.north(points[at + 1])).append(
                    ",\"lon\":").append(place.east(points[at])).append("}");
        }
        return said.append("],\"tags\":{").append(tags).append("}}").toString();
    }

    private List<MappedWays.Way> ways() {
        return new MappedWays(place).read(Stream.of(
                thing("\"highway\":\"primary\"", -900, 0, 900, 0),
                thing("\"highway\":\"footway\"", -900, 300, 900, 300),
                thing("\"aeroway\":\"runway\"", -500, -900, -500, 900),
                thing("\"aeroway\":\"apron\"", -900, 500, -700, 500, -700, 700, -900, 700, -900, 500),
                thing("\"leisure\":\"sports_centre\",\"sport\":\"motor\"", 200, -400, 600, -400, 600, 400, 200, 400,
                        200, -400),
                thing("\"leisure\":\"sports_centre\",\"sport\":\"tennis\"", 700, 600, 800, 600, 800, 700, 700, 600),
                thing("\"landuse\":\"orchard\",\"trees\":\"oil_palms\"", 200, 600, 400, 600, 400, 800, 200, 800, 200,
                        600),
                thing("\"landuse\":\"orchard\",\"trees\":\"apple_trees\"", 200, -800, 400, -800, 400, -600, 200, -800))
                .collect(Collectors.joining(",", "{\"elements\":[", "]}")));
    }

    @Test
    void whatIsBuiltAndNoHouseIsReadAndAPathATennisCourtAndAppleTreesAreLeftOut() {
        final List<MappedWays.Way> ways = ways();
        assertEquals(List.of(MappedWays.Sort.ROAD, MappedWays.Sort.AIRFIELD, MappedWays.Sort.AIRFIELD,
                MappedWays.Sort.CIRCUIT, MappedWays.Sort.PALMS), ways.stream().map(MappedWays.Way::sort).toList());
        assertEquals(List.of(false, false, true, true, true), ways.stream().map(MappedWays.Way::outlined).toList());
    }

    @Test
    void underARoadAndOnACircuitThereIsGrassAnAirfieldIsBareAndTheRestStaysBuiltOn() {
        final Unbuilt unbuilt = new Unbuilt(place, ways());
        assertEquals(Cover.GRASS, at(unbuilt, 0, 1), "on the road");
        assertEquals(Cover.BUILT, at(unbuilt, 0, 25), "beside it");
        assertEquals(Cover.BUILT, at(unbuilt, 0, 300), "a path is no road");
        assertEquals(Cover.BARE, at(unbuilt, -500, 1), "a runway, though a road is under it");
        assertEquals(Cover.BUILT, at(unbuilt, -500, 950), "beyond its end");
        assertEquals(Cover.BARE, at(unbuilt, -800, 600), "within the apron");
        assertEquals(Cover.GRASS, at(unbuilt, 400, 300), "within the circuit's ground");
        assertEquals(Cover.BUILT, at(unbuilt, 750, 640), "a tennis court is not one");
        assertEquals(Cover.BUILT, at(unbuilt, 300, 700), "what is built among palms stays");
        assertEquals(Cover.BUILT, at(unbuilt, 5_000, 0), "beyond the place");
    }

    @Test
    void aTreeIsAPalmWithinAPlantationAndNowhereElse() {
        final Plantations palms = new Plantations(place, new PlantedAreas(ways().stream().filter(way -> way.sort()
                == MappedWays.Sort.PALMS).map(way -> new PlantedArea(PlantedArea.Planting.OIL_PALMS, way.points()
                        .stream().map(MappedWaters.At::location).toList())).toList()));
        assertTrue(palms.at(place.north(700), place.east(300)));
        assertFalse(palms.at(place.north(700), place.east(450)));
        assertFalse(palms.at(place.north(1), place.east(0)));
    }

    @Test
    void theCoverMapIsAskedOnlyWhereItHasThePlaceAsBuiltOn() {
        final LandCover cover = new LandCover();
        final Place fields = new Place("Silverstone", 52.08, -1.015, 4_000, 4_000, new Covering(9_999, 9_999, 0));
        org.junit.jupiter.api.Assumptions.assumeTrue(cover.had(52.08, -1.015), "the map is not in the cache");
        final LandCover known = new LandCover(Optional.of(new Unbuilt(fields, List.of(new MappedWays.Way(
                MappedWays.Sort.CIRCUIT, 0, List.of(new MappedWaters.At(52.07, -1.03), new MappedWaters.At(52.07, -1),
                        new MappedWaters.At(52.09, -1), new MappedWaters.At(52.09, -1.03)))))));
        int changed = 0;
        for (double north = 52.071; north < 52.089; north += 0.0002) {
            for (double east = -1.029; east < -1.001; east += 0.0002) {
                final Cover was = cover.at(north, east);
                assertEquals(was == Cover.BUILT ? Cover.GRASS : was, known.at(north, east));
                changed += was == Cover.BUILT ? 1 : 0;
            }
        }
        assertTrue(changed > 100, changed + " squares were not houses");
    }

    @Test
    void aPlaceWithNoFileHasNone() {
        assertTrue(new MappedWays(place).all().isEmpty());
    }

    private Cover at(final Unbuilt unbuilt, final double east, final double north) {
        return unbuilt.at(place.north(north), place.east(east));
    }
}
