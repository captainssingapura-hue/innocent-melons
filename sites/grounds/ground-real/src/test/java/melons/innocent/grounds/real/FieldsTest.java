package melons.innocent.grounds.real;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What grows in a farmed valley north of the Ao-Tai ridge, by the land-cover map: passed over where its file is not. */
class FieldsTest {

    private final Place place = new Place("valley", 34.055, 107.56, 8_000, 4_000, new Covering(9_999, 3_500, 3_300));
    private final CoverGrid cover = new LandCover().over(place);

    @Test
    void theValleyHasTreesFieldsOfEveryCropAndGrassTheSameEveryTimeAndNothingOnACliff() {
        Assumptions.assumeTrue(cover.known(), "the land-cover file is not in the cache");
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
    void whatIsWildLiesInPatchesOfItsOwnUnderTheTreesAndAtTheirEdgesAndNowhereTheBedBearsNothing() {
        Assumptions.assumeTrue(cover.known(), "the land-cover file is not in the cache");
        final Fields fields = new Fields(place, cover, 1_000);
        final Set<Grown> all = fields.grown((across, along) -> 0).stream().filter(one -> !one.sort().tree()).filter(
                one -> Math.abs(one.foot().across() - 40_000) <= 60_000 && Math.abs(one.foot().along()) <= 60_000)
                .collect(Collectors.toSet());
        final List<Grown> near = fields.low(40_000, 0, 60_000, (across, along) -> 0);
        assertEquals(all, new HashSet<>(near), "what is near a spot is what is there of all");
        assertEquals(all.size(), near.size(), "each of it once");
        final Set<Growing> sorts = near.stream().map(Grown::sort).collect(Collectors.toSet());
        assertTrue(sorts.containsAll(Set.of(Growing.GRASS, Growing.UNDERGROWTH, Growing.SHRUBS)), "sorts: " + sorts);
        for (final Grown one : near) {
            final Cover there = cover.at(place.north(one.foot().along() / 100), place.east(one.foot().across() / 100));
            assertTrue(one.sort() != Growing.UNDERGROWTH || there == Cover.TREES, one + " on " + there);
        }
        final Fields bare = new Fields(place, cover, 1_000, Optional.empty(), new LowPlants(place, cover, (across, along,
                high, upward) -> across < 40_000, true), Optional.empty());
        final List<Grown> left = bare.low(40_000, 0, 60_000, (across, along) -> 0);
        assertTrue(!left.isEmpty() && left.stream().allMatch(one -> one.foot().across() < 40_000), "by its bed");
        assertTrue(left.stream().map(Grown::sort).noneMatch(sort -> sort == Growing.UNDERGROWTH || sort
                == Growing.FLOWERS), "nothing under bare trees, and nothing flowers");
    }

    /** The same valley, were its woods those of the inner Alps: what trees it has if all of it lay so high. */
    private Map<Growing, Integer> alpine(final double sea) {
        final Place alps = new Place("valley", place.north(), place.east(), 4_000, 4_000, new Covering(9_999, 3_500,
                3_300, Stone.UNSAID, Woodland.ALPINE));
        final Map<Growing, Integer> counted = new EnumMap<>(Growing.class);
        new Fields(alps, cover, sea).trees(0, 0, 200_000, (across, along) -> 0).forEach(one -> counted.merge(one.sort(),
                1, Integer::sum));
        return counted;
    }

    @Test
    void alpineWoodsAreSpruceWithMoreLarchTheHigherAndStandCloser() {
        Assumptions.assumeTrue(cover.known(), "the land-cover file is not in the cache");
        final Map<Growing, Integer> low = alpine(1_300);
        final Map<Growing, Integer> high = alpine(2_300);
        assertEquals(Set.of(Growing.SPRUCE, Growing.LARCH), low.keySet());
        final double all = low.get(Growing.SPRUCE) + low.get(Growing.LARCH);
        assertEquals(0.10, low.get(Growing.LARCH) / all, 0.02);
        assertEquals(0.55, high.get(Growing.LARCH) / all, 0.02);
        final long others = new Fields(place, cover, 1_300).trees(0, 0, 200_000, (across, along) -> 0).size();
        assertEquals(3, all / others, 0.1, "three where another wood has one");
    }

    @Test
    void aFieldsCropGoesByItsShare() {
        assertEquals(Growing.CABBAGE, place.covering().farms().crop(0.1));
        assertEquals(Growing.MAIZE, Farming.UNSAID.crop(0.7));
        assertEquals(Growing.POTATO, Farming.UNSAID.crop(0.95));
        assertEquals(Growing.WHEAT, Farming.ENGLISH.crop(0.5));
        assertEquals(Growing.BARLEY, Farming.ENGLISH.crop(0.6));
        assertEquals(Growing.OILSEED_RAPE, Farming.ENGLISH.crop(0.95));
    }

    @Test
    void wherePalmsArePlantedATreeIsOneAndStandsInLineWithItsRow() {
        Assumptions.assumeTrue(cover.known(), "the land-cover file is not in the cache");
        final PlantedAreas all = new PlantedAreas(List.of(new PlantedArea(PlantedArea.Planting.OIL_PALMS, List.of(at(0,
                -2_000), at(4_000, -2_000), at(4_000, 2_000), at(0, 2_000)))));
        final Fields fields = new Fields(place, cover, 1_000, Optional.empty(), new LowPlants(place, cover, (across,
                along, high, upward) -> true, false), Optional.of(new Plantations(place, all)));
        final List<Grown> trees = fields.trees(0, 0, 200_000, (across, along) -> 0);
        final List<Grown> palms = trees.stream().filter(tree -> tree.sort() == Growing.OIL_PALM).toList();
        assertTrue(palms.size() > 100 && palms.size() < trees.size(), palms.size() + " of " + trees.size());
        assertTrue(palms.stream().allMatch(palm -> palm.foot().across() > 0), "only where they are planted");
        assertTrue(trees.stream().filter(tree -> tree.foot().across() > 1_000).allMatch(palms::contains), "and there"
                + " no other tree");
        assertTrue(palms.stream().allMatch(palm -> Math.abs(Math.floorMod(Math.round(palm.foot().along()), 1_000L)
                - 500) <= 1), "in rows ten metres apart");
    }

    private Location at(final double east, final double north) {
        return new Location(place.north(north), place.east(east));    }
}
