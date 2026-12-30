package melons.innocent.demos.aotai.road;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Overlaid;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.plants.mocks.Growing;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ridge as if it were all wood, a tree ten metres high every five, with its road through it: no tree stands in
 * what is dug, in a groundwork or in the road, whichever block answers for it, and none is told twice. What is in the
 * way is told by the shapes of them, and not by the ground they say they take. Passed over where the elevation files
 * have not been fetched.
 */
@Tag("slow")
class AoTaiTreesTest {

    private static final double APART = 500;
    private static final double TALL = 1_000;
    private static final double SQUARE = 50_000;

    /** The ridge's heights with a tree everywhere. */
    private record Wooded(Heights land) implements Overlaid, Woods {

        @Override
        public double high(final double across, final double along) {
            return land.high(across, along);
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
            final List<Grown> all = new ArrayList<>();
            for (double x = APART * Math.ceil((across - reach) / APART); x <= across + reach; x += APART) {
                for (double z = APART * Math.ceil((along - reach) / APART); z <= along + reach; z += APART) {
                    all.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), 0, TALL
                            / Growing.BROADLEAF.high(), Growing.BROADLEAF));
                }
            }
            return all;
        }
    }

    /** Passes a test over where the elevation files have not been fetched. */
    private void had() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
    }

    private Relief wooded(final Relief land) {
        return land.having(new Wooded(land.heights().orElseThrow()));
    }

    @Test
    void noTreeStandsInTheRoadOrItsGroundworks() {
        had();
        final var base = new AoTaiRoadBase().base();
        final Relief land = wooded(base.natural());
        final List<Stretch> all = base.laid().parallelStream().map(one -> one.on(base.natural())).toList();
        final Map<String, Claim> claims = new HashMap<>();
        all.forEach(one -> claims.put(one.name(), one.takes()));
        final GroundBlocks blocks = new GroundBlocks(land, claims);
        final Set<Bounds> squares = new HashSet<>();
        claims.values().forEach(claim -> claim.parts().forEach(part -> squares.add(square(part.flat().corners()
                .getFirst()))));
        final List<Grown> left = new ArrayList<>(squares.parallelStream().flatMap(square -> blocks.terrain(square)
                .standing(square.middle().across(), square.middle().along(), SQUARE / 2).stream()).toList());
        final int terrain = left.size();
        left.addAll(claims.keySet().parallelStream().flatMap(name -> grown(blocks, name, claims.get(name)).stream())
                .toList());
        assertTrue(left.size() > terrain + 500, "some grow back under bridges: " + (left.size() - terrain));
        assertEquals(left.size(), new HashSet<>(left).size(), "none is told twice");
        assertTrue(left.size() < squares.size() * 10_000 - 5_000, "and many are gone");
        final Map<Spot, Grown> standing = new HashMap<>();
        left.forEach(tree -> standing.put(spot(tree.foot().across(), tree.foot().along()), tree));
        assertEquals(List.of(), all.parallelStream().flatMap(one -> inTheWay(one, standing).stream()).toList());
    }

    @Test
    void whoGoesAlongTheRoadIsStoppedByTheTreesUnderItsBridgesAndMeetsNoOthersThanAreSeen() {
        had();
        final Base bare = new AoTaiRoadBase().base();
        final Composed composed = new Composed(new Base(bare.title(), bare.said(), wooded(bare.natural()), bare.kinds(),
                bare.composed(), bare.lettings(), bare.furniture(), bare.called(), bare.over(), bare.start(), bare
                        .laid()));
        final Scene scene = composed.scene();
        final List<String> works = scene.roots().stream().filter(name -> name.endsWith(", its trees")).toList();
        assertTrue(works.size() > 20, "bridges have trees under them: " + works.size());
        assertTrue(works.stream().noneMatch(composed.bears()::contains), "none of which bears whoever drives");
        for (final String name : works) {
            final String work = name.substring(0, name.length() - ", its trees".length());
            final Umbrella met = scene.thing(name).umbrella();
            final Bounds round = composed.blocks().grounds().rounds().get(work);
            final double reach = Math.max(round.most().across() - round.least().across(), round.most().along() - round
                    .least().along()) / 2;
            assertEquals(composed.blocks().work(work).standing(round.middle().across(), round.middle().along(), reach)
                    .size(), met.parts(met.bounds()).size(), name);
        }
    }

    @Test
    void theRidgeHasTheForestTheMapsTellOfAndNoneOfItGrowsOnTheRoad() {
        had();
        Assumptions.assumeTrue(new LandCover().had(33.95, 107.6), "the land-cover map is not in the cache");
        final Composed composed = new Composed(new AoTaiRoadBase().base());
        final Woods woods = composed.sited().relief().heights().orElseThrow().woods().orElseThrow();
        assertTrue(composed.scene().roots().contains(Stacked.TREES));
        final Grounds grounds = composed.blocks().grounds();
        int gone = 0;
        for (final Bounds round : grounds.rounds().values()) {
            final double reach = Math.max(round.most().across() - round.least().across(), round.most().along() - round
                    .least().along()) / 2;
            final double x = round.middle().across();
            final double z = round.middle().along();
            final List<Grown> left = composed.blocks().terrain().standing(x, z, reach);
            assertTrue(left.stream().noneMatch(tree -> grounds.at(tree.foot().across(), tree.foot().along(), tree.foot()
                    .up()).isPresent()));
            gone += woods.standing(x, z, reach, composed.blocks().natural()::natural).size() - left.size();
        }
        assertTrue(gone > 200, "though many would: " + gone);
    }

    private Spot spot(final double across, final double along) {
        return new Spot(across + 0.0, 0, along + 0.0);
    }

    private Bounds square(final Spot spot) {
        final Spot least = new Spot(SQUARE * Math.floor(spot.across() / SQUARE), 0, SQUARE * Math.floor(spot.along()
                / SQUARE));
        return new Bounds(least, least.plus(new Spot(SQUARE, 0, SQUARE)));
    }

    private List<Grown> grown(final GroundBlocks blocks, final String name, final Claim claim) {
        return claim.parts().stream().map(part -> part.flat().round()).reduce(Bounds::and).map(round -> blocks.work(
                name).standing(round.middle().across(), round.middle().along(), Math.max(round.most().across() - round
                        .least().across(), round.most().along() - round.least().along()) / 2)).orElse(List.of());
    }

    /** The trees that stand where something is dug, or whose trunks are anywhere in earth, a pier, a deck or a road. */
    private List<String> inTheWay(final Stretch one, final Map<Spot, Grown> standing) {
        final List<String> found = new ArrayList<>();
        for (final Dug dug : one.dug()) {
            within(dug.round(), standing).stream().filter(tree -> dug.high(tree.foot().across(), tree.foot().along())
                    < tree.foot().up() - 1).forEach(tree -> found.add(one.name() + ", dug: " + tree.foot()));
        }
        final List<Stretch.Body> bodies = new ArrayList<>(List.of(one.banked()));
        one.laid().forEach(laid -> bodies.add(laid.body()));
        for (final Stretch.Body body : bodies) {
            for (final Umbrella.Fitted length : body.solid().lengths()) {
                final Bounds round = length.round();
                within(new Bounds(round.least().plus(body.at()), round.most().plus(body.at())), standing).stream()
                        .filter(tree -> in(length, tree.foot().minus(body.at()))).forEach(tree -> found.add(one.name()
                                + ": " + tree.foot()));
            }
        }
        return found;
    }

    /** The trees over or under a box. */
    private List<Grown> within(final Bounds box, final Map<Spot, Grown> standing) {
        final List<Grown> within = new ArrayList<>();
        for (double x = APART * Math.ceil(box.least().across() / APART); x <= box.most().across(); x += APART) {
            for (double z = APART * Math.ceil(box.least().along() / APART); z <= box.most().along(); z += APART) {
                Optional.ofNullable(standing.get(spot(x, z))).ifPresent(within::add);
            }
        }
        return within;
    }

    private boolean in(final Umbrella.Fitted length, final Spot foot) {
        for (double up = 5; up < TALL; up += 50) {
            if (length.umbrella().form().orElseThrow().off(length.stands().inward(foot.plus(new Spot(0, up, 0)))).far()
                    <= 0) {
                return true;
            }
        }
        return false;
    }
}
