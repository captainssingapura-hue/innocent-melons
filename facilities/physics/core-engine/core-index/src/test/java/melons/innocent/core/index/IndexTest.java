package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The spatial index against a search through every thing. Things of every size, from a centimetre to half a
 * kilometre, strewn over two kilometres: whatever box is asked about, the index names exactly what a search through
 * them all finds there. An empty question stops at once, looking at no more cells with ten thousand things in the
 * world than with a hundred. The one question, a cell at a size, is answered alike. A thing taken out is found no
 * more, and an index emptied keeps no cell. A mover fast and thin is found by what it passes through in the tick;
 * two movers through one place at the same part of the tick meet, and through it at different parts do not.
 */
class IndexTest {

    private final Random chance = new Random(7);

    private Bounds box(final double across, final double up, final double along, final double size) {
        return new Bounds(new Spot(across, up, along), new Spot(across + size, up + size, along + size));
    }

    /** A thing somewhere in two kilometres, from a centimetre to half a kilometre across. */
    private Bounds anywhere() {
        final double size = Math.exp(Math.log(1) + chance.nextDouble() * Math.log(50_000));
        return box(chance.nextDouble(-100_000, 100_000), chance.nextDouble(-2_000, 20_000),
                chance.nextDouble(-100_000, 100_000), size);
    }

    /** A post ten centimetres thick and three metres high, its middle 4 m across. */
    private Bounds post() {
        return new Bounds(new Spot(395, 0, -5), new Spot(405, 300, 5));
    }

    private SortedSet<String> searched(final TreeMap<String, Bounds> things, final Bounds where) {
        final SortedSet<String> found = new TreeSet<>();
        things.forEach((name, bounds) -> {
            if (bounds.overlaps(where)) {
                found.add(name);
            }
        });
        return found;
    }

    @Test
    void whateverIsAskedAboutItNamesExactlyWhatASearchThroughEveryThingFinds() {
        final Index index = new Index();
        final TreeMap<String, Bounds> things = new TreeMap<>();
        for (int thing = 0; thing < 3_000; thing++) {
            final Bounds bounds = anywhere();
            things.put("thing " + thing, bounds);
            index.entered("thing " + thing, bounds);
        }
        for (int asked = 0; asked < 3_000; asked++) {
            final Bounds where = anywhere();
            assertEquals(searched(things, where), index.within(where, new While(true)), "asked of " + where);
        }
    }

    @Test
    void steppingByTenDownToAMetreItStillNamesExactlyWhatASearchFinds() {
        final Mesh tens = new Mesh(100_000, 3, 10);
        assertEquals(100, tens.size(3), 1e-9, "a kilometre, a hundred metres, ten metres, a metre");
        assertEquals(2, tens.level(300), "a thing three metres across is entered among the ten-metre cells");
        final Index index = new Index(tens);
        final TreeMap<String, Bounds> things = new TreeMap<>();
        for (int thing = 0; thing < 3_000; thing++) {
            final Bounds bounds = anywhere();
            things.put("thing " + thing, bounds);
            index.entered("thing " + thing, bounds);
        }
        for (int asked = 0; asked < 3_000; asked++) {
            final Bounds where = anywhere();
            assertEquals(searched(things, where), index.within(where, new While(true)), "asked of " + where);
        }
    }

    @Test
    void anEmptyQuestionStopsAtOnceHoweverMuchTheWorldHolds() {
        final List<Long> looked = new ArrayList<>();
        for (final int many : new int[] {100, 10_000}) {
            final Index index = new Index();
            for (int thing = 0; thing < many; thing++) {
                // all in the world's south half
                index.entered("thing " + thing, box(chance.nextDouble(-100_000, 100_000), 0,
                        chance.nextDouble(-100_000, -1_000), chance.nextDouble(10, 2_000)));
            }
            // a box of ten metres in the empty north half
            assertTrue(index.within(box(30_000, 0, 50_000, 1_000), new While(true)).isEmpty());
            looked.add(index.looked());
        }
        assertEquals(looked.get(0), looked.get(1), "as few cells looked at with ten thousand things as a hundred");
        assertTrue(looked.get(1) <= 8, "a few cells, not thousands: " + looked.get(1));
    }

    @Test
    void theOneQuestionACellAtASizeIsAnsweredAsTheCellsOwnBoxIs() {
        final Index index = new Index();
        final TreeMap<String, Bounds> things = new TreeMap<>();
        for (int thing = 0; thing < 2_000; thing++) {
            final Bounds bounds = anywhere();
            things.put("thing " + thing, bounds);
            index.entered("thing " + thing, bounds);
        }
        final Mesh mesh = new Mesh();
        for (int asked = 0; asked < 1_000; asked++) {
            final Spot spot = anywhere().middle();
            final double size = Math.exp(chance.nextDouble() * Math.log(100_000));
            final Bounds cell = mesh.bounds(mesh.cell(mesh.level(size), spot));
            assertTrue(cell.size() >= size * 0.999 && cell.size() < 2 * size, "the level just finer: " + size);
            assertEquals(searched(things, cell), index.at(spot, size, new While(true)));
        }
    }

    @Test
    void aThingTakenOutIsFoundNoMoreAndAnEmptiedIndexKeepsNoCell() {
        final Index index = new Index();
        final Bounds here = box(500, 0, 500, 100);
        index.entered("a crate", here).entered("a melon", box(520, 0, 520, 30));
        assertEquals(List.of("a crate", "a melon"), List.copyOf(index.within(here, new While(true))));
        index.left("a crate");
        assertEquals(List.of("a melon"), List.copyOf(index.within(here, new While(true))));
        index.left("a melon");
        assertEquals(0, index.kept(), "nothing kept once everything has left");
    }

    @Test
    void aFastThinMoverIsFoundByWhatItPassesThroughInTheTick() {
        final Index index = new Index();
        // a post ten centimetres thick, and a round a centimetre across going 7.5 metres a tick past where it stands
        index.entered("a post", post());
        final Bounds from = box(0, 100, 0, 1);
        final Bounds to = box(750, 100, 0, 1);
        index.moved("a round", from, to);
        assertEquals(List.of("a post"), List.copyOf(index.met("a round")));
        // and one that passes beside it, a metre away, meets nothing
        final Index beside = new Index().entered("a post", post());
        beside.moved("a round", box(0, 100, 100, 1), box(750, 100, 100, 1));
        assertTrue(beside.met("a round").isEmpty());
    }

    @Test
    void twoMoversMeetThroughOnePlaceAtTheSamePartOfTheTickAndNotAtDifferentParts() {
        // two rounds crossing at right angles, each a centimetre across and going 7.5 metres a tick
        final Index together = new Index();
        together.moved("going east", box(-375, 100, 0, 1), box(375, 100, 0, 1));
        together.moved("going north", box(0, 100, -375, 1), box(0, 100, 375, 1));
        assertEquals(List.of("going north"), List.copyOf(together.met("going east")));
        // the second set off later, so it is at the crossing only after the first has gone through it
        final Index apart = new Index();
        apart.moved("going east", box(-375, 100, 0, 1), box(375, 100, 0, 1));
        apart.moved("going north", box(0, 100, -750, 1), box(0, 100, 0, 1));
        assertFalse(apart.met("going east").contains("going north"),
                "through one place, but not at the same part of the tick");
    }
}
