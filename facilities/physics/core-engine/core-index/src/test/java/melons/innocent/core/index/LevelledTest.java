package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Things in the index by blocks at each level, stepping by ten from a kilometre to a metre. Whatever touches a part
 * of a thing is named at every level, so nothing is missed. A thing's blocks grow tighter level by level: the open
 * corner of a thing shaped as an L is in it at a hundred metres and not at a metre. A finer composition is made only
 * when a question comes down to that thing, and once. A thing that says its own blocks is asked by those. A covering
 * is far fewer blocks than cells, and covers every part.
 */
class LevelledTest {

    private final Random chance = new Random(11);
    private final Mesh tens = new Mesh(100_000, 3, 10);

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    /** Two walls meeting at a corner, each 30 m long, 3 m high and 30 cm thick: an L, open between its arms. */
    private Blocked anL() {
        return new Blocked("the L", List.of(box(1_000, 0, 1_000, 4_000, 300, 1_030),
                box(1_000, 0, 1_000, 1_030, 300, 4_000)));
    }

    @Test
    void whateverTouchesAPartIsNamedAtEveryLevel() {
        final List<Blocked> things = new ArrayList<>();
        final Levelled levelled = new Levelled(tens);
        for (int thing = 0; thing < 40; thing++) {
            final List<Bounds> parts = new ArrayList<>();
            final double a = chance.nextDouble(-40_000, 40_000);
            final double l = chance.nextDouble(-40_000, 40_000);
            for (int part = 0; part < 30; part++) {
                final double pa = a + chance.nextDouble(0, 3_000);
                final double pu = chance.nextDouble(0, 3_000);
                final double pl = l + chance.nextDouble(0, 3_000);
                parts.add(box(pa, pu, pl, pa + chance.nextDouble(5, 600), pu + chance.nextDouble(5, 600),
                        pl + chance.nextDouble(5, 600)));
            }
            things.add(new Blocked("thing " + thing, parts));
            levelled.entered(things.get(thing));
        }
        for (int asked = 0; asked < 4_000; asked++) {
            final Blocked thing = things.get(chance.nextInt(things.size()));
            final Bounds part = thing.parts().get(chance.nextInt(thing.parts().size()));
            final Spot near = part.middle().plus(new Spot(chance.nextDouble(-400, 400), chance.nextDouble(-400, 400),
                    chance.nextDouble(-400, 400)));
            final Bounds where = new Bounds(near, chance.nextDouble(1, 150));
            if (thing.parts().stream().anyMatch(where::overlaps)) {
                for (int level = 0; level <= tens.finest(); level++) {
                    assertTrue(levelled.within(where, level, new While(true)).contains(thing.name()),
                            thing.name() + " touched and not named at level " + level);
                }
            }
        }
    }

    @Test
    void aThingsBlocksGrowTighterLevelByLevel() {
        final Levelled levelled = new Levelled(tens).entered(anL());
        // a spot in the open, between the arms of the L, 20 m from each
        final Spot open = new Spot(3_050, 150, 3_050);
        assertEquals(List.of("the L"), List.copyOf(levelled.at(open, 10_000, new While(true))),
                "at a hundred metres the L is one block, and the open corner is in it");
        assertTrue(levelled.at(open, 1_000, new While(true)).isEmpty(), "at ten metres the open corner is clear");
        assertTrue(levelled.at(open, 100, new While(true)).isEmpty(), "and at a metre");
        // a spot in a wall is named all the way down, and one a metre and a half off it only to ten metres
        final Spot inAWall = new Spot(2_000, 150, 1_015);
        final Spot beside = new Spot(2_000, 150, 1_180);
        for (final double size : new double[] {10_000, 1_000, 100}) {
            assertEquals(List.of("the L"), List.copyOf(levelled.at(inAWall, size, new While(true))));
        }
        assertFalse(levelled.at(beside, 1_000, new While(true)).isEmpty(), "within the wall's ten-metre blocks");
        assertTrue(levelled.at(beside, 100, new While(true)).isEmpty(), "and clear of its metre blocks");
    }

    @Test
    void aFinerCompositionIsMadeOnlyWhenAQuestionComesDownToThatThing() {
        final Levelled levelled = new Levelled(tens).entered(anL()).entered(new Blocked("far off",
                List.of(box(60_000, 0, 60_000, 60_500, 300, 60_500))));
        assertEquals(2, levelled.made(0), "the coarsest made as each is entered");
        assertEquals(0, levelled.made(3), "and nothing finer yet");
        levelled.at(new Spot(2_000, 150, 1_015), 100, new While(true));
        assertEquals(1, levelled.made(3), "the one asked about is made down to a metre, the other not");
        levelled.at(new Spot(2_100, 150, 1_015), 100, new While(true));
        assertEquals(1, levelled.made(3), "and made once");
    }

    @Test
    void aThingThatSaysItsOwnBlocksIsAskedByThose() {
        final Composed own = new Composed() {
            @Override
            public String name() {
                return "a tent";
            }

            @Override
            public List<Bounds> blocks(final double size) {
                // one block whatever the fineness: the tent's own say
                return List.of(box(0, 0, 0, 450, 250, 450));
            }
        };
        final Levelled levelled = new Levelled(tens).entered(own);
        assertEquals(List.of("a tent"), List.copyOf(levelled.at(new Spot(420, 220, 420), 100, new While(true))));
        assertTrue(levelled.at(new Spot(520, 220, 420), 100, new While(true)).isEmpty());
    }

    @Test
    void aCoveringIsFarFewerBlocksThanCellsAndCoversEveryPart() {
        // a slab 20 m by 10 m and 20 cm thick, on four columns 3 m high
        final List<Bounds> parts = List.of(box(0, 300, 0, 2_000, 320, 1_000), box(0, 0, 0, 40, 300, 40),
                box(1_960, 0, 0, 2_000, 300, 40), box(0, 0, 960, 40, 300, 1_000),
                box(1_960, 0, 960, 2_000, 300, 1_000));
        final List<Bounds> blocks = new Covering(parts, 100).blocks();
        assertTrue(blocks.size() <= 8, "a handful of blocks, where the cells are over two hundred: " + blocks.size());
        for (final Bounds part : parts) {
            for (int tried = 0; tried < 200; tried++) {
                final Spot in = part.least().plus(new Spot(chance.nextDouble() * (part.most().across()
                        - part.least().across()), chance.nextDouble() * (part.most().up() - part.least().up()),
                        chance.nextDouble() * (part.most().along() - part.least().along())));
                assertTrue(blocks.stream().anyMatch(block -> block.overlaps(new Bounds(in, 0))), "covered: " + in);
            }
        }
    }
}
