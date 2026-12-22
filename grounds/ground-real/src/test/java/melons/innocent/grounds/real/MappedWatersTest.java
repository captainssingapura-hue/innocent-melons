package melons.innocent.grounds.real;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the map answers is read water by water: an outline that stands with what the map calls it and its name in
 * whatever script, a line that runs, a relation by its first outer way; and what is no water is left out.
 */
class MappedWatersTest {

    private final Place place = new Place("aotai");
    private final String answered = "{\"elements\":[{\"type\":\"way\",\"id\":1,\"bounds\":{\"minlat\":33.95,"
            + "\"minlon\":107.76,\"maxlat\":33.951,\"maxlon\":107.761},\"nodes\":[1,2,3,4,1],\"geometry\":["
            + "{\"lat\":33.95,\"lon\":107.76},{\"lat\":33.95,\"lon\":107.761},{\"lat\":33.951,\"lon\":107.761},"
            + "{\"lat\":33.951,\"lon\":107.76},{\"lat\":33.95,\"lon\":107.76}],\"tags\":{\"name\":"
            + "\"\\u5927\\u7237\\u6d77\",\"natural\":\"water\",\"water\":\"lake\"}},{\"type\": \"way\", "
            + "\"id\": 2, \"geometry\": [{\"lat\": 33.9, \"lon\": 107.7}, {\"lat\": 33.91, \"lon\": 107.7}], "
            + "\"tags\": {\"waterway\": \"stream\"}},{\"type\":\"relation\",\"id\":3,\"members\":[{\"type\":"
            + "\"way\",\"ref\":9,\"role\":\"outer\",\"geometry\":[{\"lat\":34.0,\"lon\":107.5},{\"lat\":34.0,"
            + "\"lon\":107.51},{\"lat\":34.01,\"lon\":107.5}]},{\"type\":\"way\",\"ref\":10,\"role\":\"inner\","
            + "\"geometry\":[{\"lat\":34.001,\"lon\":107.501}]}],\"tags\":{\"natural\":\"water\",\"water\":"
            + "\"reservoir\"}},{\"type\":\"way\",\"id\":4,\"geometry\":[{\"lat\":34.0,\"lon\":107.5},{\"lat\":"
            + "34.0,\"lon\":107.6}],\"tags\":{\"highway\":\"path\"}}]}";

    @Test
    void eachWayOrRelationThatIsWaterIsReadWithWhatItIsCalledAndItsNameInAnyScript() {
        final List<MappedWaters.Water> all = new MappedWaters(place).read(answered);
        assertEquals(3, all.size(), "the path is no water");
        final MappedWaters.Water lake = all.get(0);
        assertEquals(MappedWaters.Lies.STANDING, lake.lies());
        assertEquals("lake", lake.sort());
        assertEquals("\u5927\u7237\u6d77", lake.name());
        assertEquals(5, lake.points().size());
        // a thousandth of a degree each way: some 111 m north and 92 east
        assertEquals(place.northward() * 0.001 * place.eastward() * 0.001, lake.area(place), 1);
        assertEquals(33.9505, lake.middle().north(), 1e-9);
        final MappedWaters.Water stream = all.get(1);
        assertEquals(MappedWaters.Lies.RUNNING, stream.lies());
        assertEquals("stream", stream.sort());
        assertEquals("", stream.name());
        assertEquals(place.northward() * 0.01, stream.length(place), 1e-6);
        assertEquals(0, stream.area(place), 1e-9, "a line takes up no ground");
        final MappedWaters.Water reservoir = all.get(2);
        assertEquals("reservoir", reservoir.sort());
        assertEquals(3, reservoir.points().size(), "its first outer way's points alone");
    }

    @Test
    void aPlaceWithNoFileHasNoWater() {
        System.setProperty("waters.cache", "no-such-folder-of-waters");
        try {
            assertTrue(new MappedWaters(place).all().isEmpty());
        } finally {
            System.clearProperty("waters.cache");
        }
    }
}
