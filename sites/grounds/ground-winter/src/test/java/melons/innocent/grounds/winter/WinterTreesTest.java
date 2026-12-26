package melons.innocent.grounds.winter;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.tree.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How high a tree's foot is set on a land: on the level where the land says, and on a slope as low as the land is at
 * the downhill side of its trunk, so that no part of the trunk's foot hangs in the air.
 */
class WinterTreesTest {

    private static final double SIDE = 100_000;

    private Relief sloping(final double grade) {
        return new Relief(new Heights() {

            @Override
            public double high(final double across, final double along) {
                return 20_000 + grade * across;
            }

            @Override
            public Ground cover(final double high, final double upward) {
                return Ground.SOIL;
            }
        }, SIDE, SIDE, 100_000, 2_500);
    }

    private Grown tree(final Relief land, final double sized) {
        return new Grown(new Spot(1_000, land.high(1_000, 2_000), 2_000), new Spot(0, 1, 0), 40, sized,
                Growing.BROADLEAF);
    }

    @Test
    void onTheLevelATreeStandsWhereTheLandIs() {
        final Relief land = sloping(0);
        assertEquals(land.high(1_000, 2_000), new WinterTrees(land, 0).rooted(tree(land, 1), Kind.OAK), 1e-6);
    }

    @Test
    void onASlopeItsFootIsNoHigherThanTheLandAllRoundItsTrunk() {
        final Relief land = sloping(0.7);
        for (final Kind kind : new Kind[] {Kind.OAK, Kind.WALNUT, Kind.BIRCH, Kind.PINE}) {
            final Grown tree = tree(land, 1.1);
            final double foot = new WinterTrees(land, 0).rooted(tree, kind);
            final double out = kind.habit().trunkThick() * kind.habit().flare() * 1.1;
            for (int step = 0; step < 360; step += 5) {
                final double here = land.high(1_000 + out * Math.cos(Math.toRadians(step)),
                        2_000 + out * Math.sin(Math.toRadians(step)));
                assertTrue(foot <= here + 0.5, kind + " hangs " + (foot - here) + " cm over the land");
            }
            assertTrue(land.high(1_000, 2_000) - foot < 2 * out, kind + " is sunk no more than its trunk asks");
        }
    }
}
