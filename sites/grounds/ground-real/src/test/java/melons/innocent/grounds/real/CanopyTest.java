package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** How high the trees are on a piece of Mount Tai's south side: passed over where the maps of it are not there. */
class CanopyTest {

    private final Place place = new Place("Mount Tai's south side", 36.235, 117.1, 9_000, 9_000, new Covering(9_999,
            9_999, 9_999));
    private final LandCover cover = new LandCover();
    private final TreeHeights heights = new TreeHeights();

    private Canopy canopy() {
        assumeTrue(cover.had(place.north(), place.east()) && heights.had(place), "the maps are not in the cache");
        return new Canopy(place, cover, new MappedTallness(place, heights));
    }

    @Test
    void treesReachUpWhereThereAreWoodsAndNowhereElse() {
        final Canopy canopy = canopy();
        double woods = 0;
        int looked = 0;
        for (double across = -390_000; across < 400_000; across += 7_000) {
            for (double along = -390_000; along < 400_000; along += 7_000) {
                boolean all = true;
                boolean none = true;
                for (int side = 0; side < 49; side++) {
                    final boolean trees = cover.at(place.north(along / 100 + (side / 7 - 3) * 8), place.east(across
                            / 100 + (side % 7 - 3) * 8)) == Cover.TREES;
                    all &= trees;
                    none &= !trees;
                }
                final double over = canopy.over(across, along);
                assertTrue(!none || over == 0, "nothing stands there, " + over + " cm high");
                woods += all ? over : 0;
                looked += all ? 1 : 0;
            }
        }
        assertEquals(1_800, woods / looked, 500, "a wood is so high on the mean");
    }

    @Test
    void theGroundIsLowerThanItWasMeasuredByAShareOfTheTreesThatGrowsWithTheSlope() {
        final Canopy canopy = canopy();
        final int wide = 289;
        final float[] level = new float[wide * wide];
        final float[] steep = new float[wide * wide];
        for (int point = 0; point < level.length; point++) {
            steep[point] = point % wide * 25F;
        }
        final float[] under = canopy.ground(level, wide, 3_125);
        final float[] beneath = canopy.ground(steep, wide, 3_125);
        double least = 0;
        for (int point = 0; point < level.length; point++) {
            final double off = under[point];
            least = Math.min(least, off);
            assertTrue(off <= 0 && off > -2, "level, hardly lower: " + off);
            // at the sides the slope is had from one side only, and is less
            if (point % wide > 0 && point % wide < wide - 1) {
                assertEquals(off * 0.38 / 0.04, beneath[point] - steep[point], 0.01);
            }
        }
        assertTrue(least < -0.5);
    }

    @Test
    void aTreeIsAsHighAsTheWoodItIsIn() {
        final Canopy canopy = canopy();
        final RealLand land = new RealLand(place, 5);
        final Relief relief = land.relief();
        final Woods woods = relief.heights().orElseThrow().woods().orElseThrow();
        assertFalse(relief.heights().orElseThrow().grows(), "its trees are only asked for about a spot");
        final List<Grown> trees = woods.standing(20_000, 90_000, 30_000, relief::high);
        assertTrue(trees.size() > 500, trees.size() + " trees");
        for (final Grown tree : trees) {
            final double tall = tree.sized() * (tree.sort() == Growing.CONIFER ? Fields.CONIFER : Fields.BROADLEAF);
            final double wood = Math.max(300, canopy.over(tree.foot().across(), tree.foot().along()));
            assertTrue(tree.sort().tree() && tall >= 0.8 * wood - 1e-6 && tall <= 1.05 * wood + 1e-6, tree.toString());
        }
        assertEquals(trees.stream().filter(tree -> tree.foot().across() < 20_000).toList().size(), woods.standing(5_000,
                90_000, 30_000, relief::high).stream().filter(tree -> tree.foot().across() >= -10_000 && tree.foot()
                        .across() < 20_000).toList().size(), "the same ones, whoever asks");
    }

    @Test
    void whereNoMapSaysTheTreesAreAsTallAsTheRuleHasThemAndTheLandIsLeftAsItIs() {
        assumeTrue(cover.had(place.north(), place.east()), "the map is not in the cache");
        final Canopy ruled = new Canopy(place, cover, new RuledTallness(1_000, (east, north) -> 600));
        final float[] steep = new float[289 * 289];
        for (int point = 0; point < steep.length; point++) {
            steep[point] = point % 289 * 25F;
        }
        assertArrayEquals(steep, ruled.ground(steep, 289, 3_125));
        double most = 0;
        for (double across = -390_000; across < 400_000; across += 7_000) {
            most = Math.max(most, ruled.over(across, 90_000));
        }
        assertEquals(1_000, most, 1, "halfway to their least, 400 m under where they end");
        assertEquals(1_000, ruled.tree(0, 90_000), 1, "a tree is as tall as that, though it stand alone");
    }

    @Test
    void aSmallPlacesWoodsAreTheVeryTreesThatGrowThereAndItIsNoLowerForThem() {
        final Place valley = new Place("valley", 34.055, 107.56, 2_000, 2_000, new Covering(9_999, 3_500, 3_300));
        assumeTrue(new Elevation().has(valley.southmost(), valley.westmost()) && cover.had(valley.north(), valley
                .east()), "the maps are not in the cache");
        final Relief relief = new RealLand(valley, 5).relief();
        final Heights land = relief.heights().orElseThrow();
        assertTrue(land.grows());
        final List<Grown> told = land.grown(relief::high).stream().filter(one -> one.sort().tree()).toList();
        final List<Grown> stood = land.woods().orElseThrow().standing(0, 0, 100_000, relief::high);
        assertTrue(told.size() > 1_000, told.size() + " trees");
        assertEquals(new HashSet<>(told), new HashSet<>(stood));
        assertEquals(told.size(), stood.size(), "each of them once");
    }

    @Test
    void withNoFilesNoPlaceIsHad() {
        assertFalse(new TreeHeights(Path.of("nowhere at all"), true).had(place));
        assertFalse(new TreeHeights(Path.of(System.getProperty("user.home")), false).had(place));
    }
}
