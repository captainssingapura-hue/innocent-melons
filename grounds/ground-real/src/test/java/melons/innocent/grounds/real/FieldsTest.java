package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What grows in a farmed valley north of the Ao-Tai ridge, by the land-cover map: passed over where its file is not. */
class FieldsTest {

    private final Place place = new Place("valley", 34.055, 107.56, 8_000, 4_000, new Covering(9_999, 3_500, 3_300));
    private final LandCover cover = new LandCover();

    @Test
    void theValleyHasTreesFieldsOfEveryCropAndGrassTheSameEveryTimeAndNothingOnACliff() {
        Assumptions.assumeTrue(cover.had(place.north(), place.east()), "the land-cover file is not in the cache");
        final List<Grown> grown = new Fields(place, cover, 1_000).grown((across, along) -> 0);
        final Map<Growing, Integer> counted = new EnumMap<>(Growing.class);
        grown.forEach(one -> counted.merge(one.sort(), 1, Integer::sum));
        System.out.println("what grows in the valley: " + grown.size() + " " + counted);
        for (final Growing sort : List.of(Growing.BROADLEAF, Growing.CONIFER, Growing.GRASS, Growing.CABBAGE,
                Growing.LETTUCE, Growing.CAULIFLOWER, Growing.TOMATO, Growing.MAIZE, Growing.POTATO)) {
            assertTrue(counted.getOrDefault(sort, 0) > 0, "some " + sort);
        }
        assertTrue(counted.get(Growing.BROADLEAF) > counted.get(Growing.CONIFER), "broadleaves mostly, so low down");
        assertEquals(grown, new Fields(place, cover, 1_000).grown((across, along) -> 0), "the same every time");
        assertTrue(grown.stream().allMatch(one -> one.sort().tree() == (one.up().up() == 1 && one.up().across() == 0)
                || one.up().up() == 1), "a tree stands straight up");
        assertEquals(0, new Fields(place, cover, 1_000).grown((across, along) -> across * 2).size(),
                "nothing on a slope of two up for one along");
    }

    @Test
    void aFieldsCropGoesByItsShare() {
        final Fields fields = new Fields(place, cover, 0);
        assertEquals(Growing.CABBAGE, fields.crop(0.1));
        assertEquals(Growing.MAIZE, fields.crop(0.7));
        assertEquals(Growing.POTATO, fields.crop(0.95));
    }
}
