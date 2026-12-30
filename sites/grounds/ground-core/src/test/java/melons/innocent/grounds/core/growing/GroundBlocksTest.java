package melons.innocent.grounds.core.growing;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import melons.innocent.plants.mocks.Growing;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Blocks of ground that each answer for what grows on their own, on land that is all wood. */
class GroundBlocksTest {

    private static final double HALF = 10_000;
    private static final double TALL = 1_000;

    /** A slope with a tree every five metres, ten metres high, and a patch of grass beside each. */
    private record Wooded() implements Heights, Woods {

        @Override
        public double high(final double across, final double along) {
            return 0.1 * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return upward < 0.5 ? Ground.ROCK : Ground.FOREST;
        }

        @Override
        public Optional<Woods> woods() {
            return Optional.of(this);
        }

        @Override
        public double over(final double across, final double along) {
            return TALL;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            return each(across, along, reach, high, 0, Growing.BROADLEAF, TALL / Growing.BROADLEAF.high());
        }

        @Override
        public List<Grown> low(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
            return each(across, along, reach, high, 100, Growing.GRASS, 1);
        }

        private List<Grown> each(final double across, final double along, final double reach,
                                 final DoubleBinaryOperator high, final double off, final Growing sort,
                                 final double sized) {
            final List<Grown> all = new ArrayList<>();
            for (double x = 500 * Math.ceil((across - reach - off) / 500) + off; x <= across + reach; x += 500) {
                for (double z = 500 * Math.ceil((along - reach) / 500); z <= along + reach; z += 500) {
                    all.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), 0, sized, sort));
                }
            }
            return all;
        }
    }

    private final Relief land = new Relief(new Wooded(), 2 * HALF, 2 * HALF, 10_000, 1_000);

    /** An oblong of ground, level so high. */
    private List<Flat> oblong(final double west, final double south, final double east, final double north,
                              final double up) {
        return List.of(new Flat(List.of(new Spot(west, up, south), new Spot(east, up, south), new Spot(east, up, north),
                new Spot(west, up, north))));
    }

    private Bounds square(final double west, final double south, final double size) {
        return new Bounds(new Spot(west, 0, south), new Spot(west + size, 0, south + size));
    }

    private List<Grown> terrain(final GroundBlocks blocks, final double size) {
        final List<Grown> all = new ArrayList<>();
        for (double x = -HALF; x < HALF; x += size) {
            for (double z = -HALF; z < HALF; z += size) {
                all.addAll(blocks.terrain(square(x, z, size)).standing(x + size / 2, z + size / 2, size / 2));
            }
        }
        return all;
    }

    private List<Grown> trees(final GroundBlocks blocks, final String work) {
        return blocks.work(work).standing(0, 0, HALF);
    }

    @Test
    void everyTreeIsOnOneBlockHoweverTheLandIsParted() {
        final GroundBlocks bare = new GroundBlocks(land, Map.of());
        final GroundBlocks built = new GroundBlocks(land, Map.of("a bridge", new Claim().and(Part.Is.SPANNED, oblong(
                -3_000, -9_000, 3_000, 9_000, 1_200))));
        assertEquals(1_600, terrain(bare, 5_000).size(), "forty by forty");
        for (final double size : new double[] {1_000, 2_500, 20_000}) {
            assertEquals(new HashSet<>(terrain(bare, 5_000)), new HashSet<>(terrain(bare, size)));
            final List<Grown> all = new ArrayList<>(terrain(built, size));
            all.addAll(trees(built, "a bridge"));
            assertEquals(List.of("a bridge"), List.copyOf(built.grounds().rounds().keySet()));
            assertEquals(all.size(), new HashSet<>(all).size(), "none is told twice");
            assertTrue(terrain(bare, 5_000).containsAll(all), "and each is as it was");
            assertEquals(new HashSet<>(all), new HashSet<>(built.all().stream().filter(one -> one.sort().tree()
                    && one.foot().across() < HALF && one.foot().along() < HALF).toList()), "and the same at once");
        }
    }

    @Test
    void nothingGrowsOnGroundThatIsDugOrBankedUpAndAllElseStands() {
        // level at four metres: dug where the slope is higher, to the east of forty metres, and banked up to the west
        final Claim road = new Claim().and(Part.Is.DUG, oblong(1_950, -1_050, 6_050, 1_050, 400)).and(Part.Is.RAISED,
                oblong(1_950, -1_050, 6_050, 1_050, 400));
        final GroundBlocks blocks = new GroundBlocks(land, Map.of("a road", road));
        final List<Grown> left = terrain(blocks, 5_000);
        assertEquals(1_600 - 9 * 5, left.size());
        assertTrue(left.stream().noneMatch(one -> one.foot().across() > 1_950 && one.foot().across() < 6_050 && Math
                .abs(one.foot().along()) < 1_050));
        assertEquals(List.of(), trees(blocks, "a road"));
        assertEquals(List.of(), blocks.work("a road").low(0, 0, HALF));
        assertEquals(0, blocks.terrain(square(0, -5_000, 10_000)).over(4_000, 0), "nor is there a wood far off");
        assertEquals(TALL, blocks.terrain(square(0, -5_000, 10_000)).over(4_000, 2_000));
    }

    @Test
    void whatIsDugOnlyWhereTheLandIsLowerAlreadyIsNobodys() {
        final GroundBlocks blocks = new GroundBlocks(land, Map.of("over it", new Claim().and(Part.Is.DUG, oblong(-2_000,
                -2_000, 2_000, 2_000, 500)), "in it", new Claim().and(Part.Is.RAISED, oblong(-2_000, -2_000, 2_000,
                        2_000, -500))));
        assertEquals(1_600, terrain(blocks, 5_000).size());
    }

    @Test
    void whatStaysUnderABridgeStandsThereAndIsTheBridges() {
        // its underside is level, and the land comes up to within eleven metres of it ten metres to the east
        final GroundBlocks blocks = new GroundBlocks(land, Map.of("a bridge", new Claim().and(Part.Is.SPANNED, oblong(
                -5_100, -300, 5_100, 300, 1_200))));
        final List<Grown> under = trees(blocks, "a bridge");
        assertEquals(1_600 - 21, terrain(blocks, 5_000).size());
        assertEquals(13, under.size(), "from fifty metres west to ten east");
        assertTrue(under.stream().allMatch(one -> one.foot().up() + TALL + 100 <= 1_200));
        assertEquals(1_200 - 200 - 100, blocks.work("a bridge").over(2_000, 0), 1e-9, "the wood is no higher there");
        assertEquals(21, blocks.work("a bridge").low(0, 0, HALF).size(), "and grass grows under all of it");
    }

    @Test
    void aClaimSharesThePiecesThatItsGroundworkHasAlready() {
        final List<Flat> dug = oblong(-100, -100, 100, 100, 0);
        final Claim claim = new Claim().and(Part.Is.DUG, oblong(-100, -100, 100, 100, 0)).and(Part.Is.RAISED, oblong(
                100, -100, 200, 100, 0));
        final Claim shared = claim.sharing(dug);
        assertEquals(claim, shared, "it says the same");
        assertSame(dug.getFirst(), shared.parts().getFirst().flat());
    }

    @Test
    void aPatchReachesOverNoGroundWhereItCouldNotGrow() {
        // patches of five metres, their middles at one metre and every five from there, beside a road from three metres
        final GroundBlocks road = new GroundBlocks(land, Map.of("a road", new Claim().and(Part.Is.RAISED, oblong(300,
                -HALF, 900, HALF, 2_000))));
        final List<Double> across = road.terrain().low(0, 0, 2_000).stream().map(one -> one.foot().across()).distinct()
                .sorted().toList();
        // but halves of what would, and quarters, on either side up to where the next would reach over it
        assertEquals(List.of(-1_900.0, -1_400.0, -900.0, -400.0, -25.0, 162.5, 1_037.5, 1_225.0, 1_600.0), across,
                "none reaches over it");
        // and under a bridge that is high enough they lie as they did, over its edge too
        final GroundBlocks bridge = new GroundBlocks(land, Map.of("a bridge", new Claim().and(Part.Is.SPANNED, oblong(
                300, -HALF, 900, HALF, 2_000))));
        assertEquals(new GroundBlocks(land, Map.of()).terrain().low(0, 0, 1_500).size(), bridge.terrain().low(0, 0,
                1_500).size() + bridge.work("a bridge").low(0, 0, 1_500).size());
    }

    @Test
    void onEarthOverSomethingBuiltGrowsWhatIsLowAndStandsOnThat() {
        final GroundBlocks blocks = new GroundBlocks(land, Map.of("a tunnel", new Claim().and(Part.Is.COVERED, oblong(
                -800, -800, 800, 800, 300)).and(Part.Is.DUG, oblong(-1_400, -1_400, 1_400, 1_400, -700))));
        assertEquals(List.of(), trees(blocks, "a tunnel"));
        final List<Grown> low = blocks.work("a tunnel").low(0, 0, HALF);
        // six that lie on it with all of them, and at its edges the parts of others that do
        assertEquals(6, low.stream().filter(one -> one.sized() == 1).count());
        assertTrue(low.stream().anyMatch(one -> one.sized() == 0.5));
        assertTrue(low.stream().allMatch(one -> one.sized() >= 0.25 && Math.max(Math.abs(one.foot().across()), Math
                .abs(one.foot().along())) + one.sort().aside() * one.sized() <= 800));
        assertTrue(low.stream().allMatch(one -> one.foot().up() == 300));
        assertEquals(1_600 - 25, terrain(blocks, 5_000).size(), "and in what is dug beside it nothing");
    }

    /** A slope along the land, going up to the north by {@code rise} from so high where along is nothing. */
    private List<Flat> slope(final double west, final double east, final double wide, final double low,
                             final double rise) {
        return List.of(new Flat(List.of(new Spot(west, low, 0), new Spot(east, low, 0), new Spot(east, low + rise
                * wide, wide), new Spot(west, low + rise * wide, wide))));
    }

    @Test
    void onASlopeThatWasMadeGrowsWhatIsLowAndLiesAlongItAndNothingWhereItIsTooSteep() {
        // the land is from four metres high to eight there, and what is dug from two below that
        final GroundBlocks cut = new GroundBlocks(land, Map.of("a road", new Claim().earthwork(List.of(), slope(6_000,
                8_000, 800, -200, 0.7), List.of(), List.of())));
        final List<Grown> low = cut.work("a road").low(7_000, 0, 2_000);
        assertEquals(List.of(), trees(cut, "a road"));
        assertTrue(low.size() > 6, "there is some: " + low.size());
        for (final Grown one : low) {
            assertEquals(-200 + 0.7 * one.foot().along(), one.foot().up(), 1e-6);
            assertEquals(0.7, -one.up().along() / one.up().up(), 1e-6, "as steep as it is");
            assertTrue(one.foot().along() - one.sort().aside() * one.sized() >= 0, "all of it on the slope");
        }
        final GroundBlocks steep = new GroundBlocks(land, Map.of("a road", new Claim().earthwork(List.of(), slope(6_000,
                8_000, 800, -2_000, 2), List.of(), List.of())));
        assertEquals(List.of(), steep.work("a road").low(7_000, 0, 2_000), "it is rock");
    }

    @Test
    void whereSlopesAreOverEachOtherItGrowsOnTheOneThatIsSeen() {
        final Claim cut = new Claim().earthwork(List.of(), slope(6_000, 8_000, 800, 100, 0.2), List.of(), List.of());
        final Claim deeper = new Claim().earthwork(List.of(), slope(6_000, 8_000, 800, 0, 0.2), List.of(), List.of());
        final Claim banked = new Claim().earthwork(List.of(), List.of(), List.of(), slope(6_000, 8_000, 800, 900,
                0.2));
        final Grounds dug = new Grounds(Map.of("a", cut, "b", deeper));
        assertEquals("b", dug.at(7_000, 400, 700).orElseThrow().of());
        assertEquals("c", new Grounds(Map.of("a", cut, "b", deeper, "c", banked)).at(7_000, 400, 700).orElseThrow()
                .of());
    }

    @Test
    void ofSeveralItIsTheOnesThatLeavesTheLeastWhicheverIsToldFirst() {
        final Claim bridge = new Claim().and(Part.Is.SPANNED, oblong(-5_100, -300, 5_100, 300, 1_200));
        final Claim road = new Claim().and(Part.Is.DUG, oblong(-1_100, -5_100, 100, 5_100, -200));
        final Claim lower = new Claim().and(Part.Is.SPANNED, oblong(-5_100, -300, 5_100, 300, 700));
        final Map<String, Claim> claims = Map.of("a", bridge, "b", road, "c", lower);
        final GroundBlocks blocks = new GroundBlocks(land, claims);
        assertEquals("b", blocks.grounds().at(0, 0, 0).orElseThrow().of());
        assertEquals("c", blocks.grounds().at(500, 0, 50).orElseThrow().of());
        assertEquals(Optional.empty(), blocks.grounds().at(3_000, 3_000, 300));
        assertEquals(List.of("a", "b", "c"), List.copyOf(blocks.works(square(-500, -500, 1_000))));
        assertEquals(List.of(), trees(blocks, "a"));
        assertEquals(List.of(), trees(blocks, "b"));
        // under the lower of the two, where the slope is six metres and more down
        final List<Grown> under = trees(blocks, "c");
        assertEquals(3, under.size());
        assertTrue(under.stream().allMatch(one -> one.foot().across() <= -4_000));
    }

    @Test
    void whoAsksHowHighATreeMayBeIsToldByWhoeverHasTheGround() {
        final Grounds grounds = new Grounds(Map.of("a road", new Claim().and(Part.Is.RAISED, oblong(0, 0, 900, 900,
                500)), "a bridge", new Claim().and(Part.Is.SPANNED, oblong(3_000, 0, 3_900, 900, 2_000))));
        assertEquals(0, grounds.room(500, 500, 50));
        assertEquals(2_000 - 350 - 100, grounds.room(3_500, 500, 350), "up to a metre under it");
        assertEquals(Double.POSITIVE_INFINITY, grounds.room(-500, 500, -50));
        assertEquals(Set.of(square(0, 0, 1_000), square(3_000, 0, 1_000)), Set.copyOf(grounds.squares()));
    }
}
