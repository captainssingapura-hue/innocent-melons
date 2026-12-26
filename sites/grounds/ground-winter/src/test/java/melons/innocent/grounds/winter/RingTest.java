package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.walk.Mantle;
import melons.innocent.plants.walk.WoodDrawn;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which tree is a card: each tree is one thing at any distance, by itself, then a card, then the mass's, and never back;
 * the trees change scattered over a band and not all at once; and over that band the mass is told to be there just as
 * much as there are trees left to it.
 */
class RingTest {

    private final Ring ring = new Ring(20_000, 100_000);
    private final List<WoodDrawn.Planted> trees = planted(40);

    private List<WoodDrawn.Planted> planted(final int across) {
        final List<WoodDrawn.Planted> all = new ArrayList<>();
        for (int tree = 0; tree < across * across; tree++) {
            all.add(new WoodDrawn.Planted(0, new Mat4(new Vec3(1_000 * (tree % across) + 500, 3 * tree, 1_000
                    * (double) (tree / across) - 500)), 1));
        }
        return all;
    }

    @Test
    void aTreeGoesFromItselfToACardToTheMassAsItGetsFurtherOffAndNeverBack() {
        for (final double own : new double[] {0, 0.3, 0.999}) {
            Ring.As was = Ring.As.ITSELF;
            for (double far = 0; far < 200_000; far += 50) {
                final Ring.As as = ring.as(far, own);
                assertTrue(as.ordinal() >= was.ordinal(), as + " after " + was + " at " + far);
                was = as;
            }
            assertEquals(Ring.As.MASS, was);
        }
        assertEquals(Ring.As.ITSELF, ring.as(16_900, 0));
        assertEquals(Ring.As.CARD, ring.as(23_100, 0.9999));
        assertEquals(Ring.As.CARD, ring.as(84_900, 0));
        assertEquals(Ring.As.MASS, ring.as(115_100, 0.9999));
    }

    @Test
    void whereTreesChangeIsScatteredEvenlyAndTheSameEveryTime() {
        final int[] tenths = new int[10];
        for (final WoodDrawn.Planted tree : trees) {
            tenths[(int) (10 * ring.own(tree))]++;
            assertEquals(ring.own(tree), ring.own(new WoodDrawn.Planted(3, tree.placed(), 2)));
        }
        for (final int tenth : tenths) {
            assertEquals(trees.size() / 10.0, tenth, 45);
        }
    }

    @Test
    void theMassIsThereAsMuchAsThereAreTreesLeftToIt() {
        final Mantle mantle = new Mantle(List.of(new WoodDrawn.Grown(Kind.BIRCH, Kind.BIRCH.tree(1))), List.of(1.0),
                100_000, 100_000, 30_000);
        final Vec3 told = mantle.within(ring.from(), ring.to());
        for (double far = 60_000; far < 140_000; far += 2_500) {
            final double at = far;
            final long its = trees.stream().filter(tree -> ring.as(at, ring.own(tree)) == Ring.As.MASS).count();
            assertEquals((double) its / trees.size(), ring.massed(far), 0.04, "at " + far);
            assertEquals(ring.massed(far), Math.clamp((far - told.x()) * told.y(), 0, 1), 1e-9);
        }
    }

    @Test
    void withNoCardsATreeIsByItselfOrTheMasssAndTheMassIsWhole() {
        final Ring none = new Ring(20_000, 0);
        for (double far = 0; far < 100_000; far += 700) {
            assertFalse(none.as(far, 0.4) == Ring.As.CARD);
            assertEquals(1, none.massed(far + 1), 0);
        }
    }

    @Test
    void whatIsSaidOfAllTreesBetweenTwoDistancesHoldsOfEach() {
        final Random chance = new Random(4);
        for (int one = 0; one < 4_000; one++) {
            final double least = chance.nextDouble() * 150_000;
            final double most = least + chance.nextDouble() * 40_000;
            final Optional<Ring.As> all = ring.all(least, most);
            for (int tree = 0; tree < 20 && all.isPresent(); tree++) {
                assertEquals(all.get(), ring.as(least + chance.nextDouble() * (most - least), chance.nextDouble()));
            }
        }
        assertEquals(Optional.of(Ring.As.CARD), ring.all(24_000, 84_000));
        assertEquals(Optional.empty(), ring.all(24_000, 90_000));
    }

    @Test
    void ofTreesThatStandTogetherThoseAreHandedOnThatAreCardsTheFurthestFirst() {
        final List<int[]> handed = new ArrayList<>();
        final Chosen chosen = new Chosen(new Vec3(20_000, 0, 20_000), trees, Ring.As.CARD, true, handed::add);
        final Vec3 eye = new Vec3(-70_000, 9_000, -5_000);
        assertTrue(chosen.blank() && chosen.stale(ring, eye));
        chosen.found(ring, eye);
        final int[] found = handed.getLast();
        assertEquals(trees.stream().filter(tree -> ring.as(tree, eye) == Ring.As.CARD).count(), found.length);
        assertTrue(found.length > 100 && found.length < trees.size() - 100, "some of them: " + found.length);
        for (int one = 0; one < found.length; one++) {
            assertEquals(Ring.As.CARD, ring.as(trees.get(found[one]), eye));
            assertTrue(one == 0 || ring.far(trees.get(found[one]), eye) <= ring.far(trees.get(found[one - 1]), eye)
                    + 0.01);
        }
        chosen.found(ring, new Vec3(-900_000, 0, 0));
        assertEquals(0, handed.getLast().length, "far off none is one");
    }

    @Test
    void theyAreLookedForAgainWhenTheEyeHasGoneFarEnoughOrRoundThemAndNotBefore() {
        final Chosen chosen = new Chosen(new Vec3(20_000, 0, 20_000), trees, Ring.As.CARD, true, some -> { });
        final Vec3 eye = new Vec3(-70_000, 9_000, -5_000);
        chosen.found(ring, eye);
        assertFalse(chosen.stale(ring, eye.plus(new Vec3(1_000, 0, 1_000))));
        assertTrue(chosen.stale(ring, eye.plus(new Vec3(3_000, 0, 0))), "some change that far on");
        assertTrue(chosen.stale(new Ring(20_000, 90_000), eye), "the ring is another");
        final Ring wide = new Ring(20_000, 300_000);
        final Vec3 amid = new Vec3(-60_000, 0, 20_000);
        chosen.found(wide, amid);
        assertFalse(chosen.stale(wide, amid.plus(new Vec3(-30_000, 0, 0))), "all cards there, and seen the same way");
        assertTrue(chosen.stale(wide, amid.plus(new Vec3(0, 0, 20_000))), "another is the furthest from there");
        chosen.found(ring, new Vec3(-900_000, 0, 0));
        assertFalse(chosen.stale(ring, new Vec3(-700_000, 0, 90_000)), "none before and none now");
    }
}
