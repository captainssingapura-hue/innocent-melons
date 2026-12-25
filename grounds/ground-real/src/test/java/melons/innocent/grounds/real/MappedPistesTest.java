package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ski runs and lifts read from what OpenStreetMap answers: a run with its grade and its name in whatever script, a
 * lift's cable, a station's outline; what is neither left out; and, where the cache has the resort's file, its own.
 */
class MappedPistesTest {

    private static final String ANSWERED = """
            {"elements": [
            {"type": "way", "id": 1, "geometry": [{"lat": 42.10, "lon": 127.49}, {"lat": 42.09, "lon": 127.50}],
             "tags": {"name": "\\u767d\\u864e", "piste:difficulty": "advanced", "piste:type": "downhill"}},
            {"type": "way", "id": 2, "geometry": [{"lat": 42.09, "lon": 127.50}, {"lat": 42.10, "lon": 127.49}],
             "tags": {"aerialway": "chair_lift", "name": "E"}},
            {"type": "way", "id": 3, "geometry": [{"lat": 42.1, "lon": 127.49}, {"lat": 42.1001, "lon": 127.49},
             {"lat": 42.1001, "lon": 127.4901}], "tags": {"aerialway": "station", "building": "yes"}},
            {"type": "way", "id": 4, "geometry": [{"lat": 42.1, "lon": 127.49}, {"lat": 42.2, "lon": 127.49}],
             "tags": {"highway": "path"}}
            ]}""";

    private final Place place = new Place("a hill", 42.10, 127.495, 8_000, 8_000, new Covering(9_999, 2_600, 2_100));

    @Test
    void aRunALiftAndAStationAreReadAndAPathIsNot() {
        final List<MappedPistes.Mapped> read = new MappedPistes(place).read(ANSWERED);
        assertEquals(3, read.size());
        assertEquals(new MappedPistes.Mapped(MappedPistes.Sort.RUN, "advanced", "白虎", List.of(
                new MappedWaters.At(42.10, 127.49), new MappedWaters.At(42.09, 127.50))), read.get(0));
        assertEquals(MappedPistes.Sort.LIFT, read.get(1).sort());
        assertEquals("chair_lift", read.get(1).kind());
        assertEquals(MappedPistes.Sort.STATION, read.get(2).sort());
        assertEquals(1_390, read.get(0).length(place), 15);
    }

    @Test
    void theResortsOwnWhereTheCacheHasThem() {
        final MappedPistes pistes = new MappedPistes(place);
        if (pistes.had()) {
            assertTrue(pistes.of(MappedPistes.Sort.RUN).size() >= 20, "runs " + pistes.of(MappedPistes.Sort.RUN)
                    .size());
            assertTrue(pistes.of(MappedPistes.Sort.STATION).size() >= 8);
            assertTrue(pistes.of(MappedPistes.Sort.LIFT).stream().anyMatch(lift -> lift.name().startsWith("帅索")));
        }
    }
}
