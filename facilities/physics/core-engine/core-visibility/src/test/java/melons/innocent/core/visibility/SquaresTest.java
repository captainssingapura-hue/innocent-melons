package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which things are in a large part of a wide world. The squares answer as asking every thing by itself does, wherever
 * it is asked about, large things and small, and things that lie on an edge of a square, as things come and go and
 * when all have gone; they look at few boxes for it, however much is in what is asked about; what is far above or
 * below is had; and a thing is here once or not at all.
 */
class SquaresTest {

    private final Random random = new Random(7);
    private final Map<Integer, Bounds> all = new TreeMap<>();
    private final Squares<Integer> squares = new Squares<>();

    /** A region that counts how often it is asked. */
    private static final class Counting implements Region {

        private final Region other;
        private int asked;

        private Counting(final Region other) {
            this.other = other;
        }

        @Override
        public Lying lying(final Bounds box) {
            asked++;
            return other.lying(box);
        }
    }

    private void come(final int from, final int many) {
        for (int one = from; one < from + many; one++) {
            // a hundred kilometres of them, half close together; one in fifty is a kilometre across
            final double wide = one % 2 == 0 ? 10_000_000 : 1_000_000;
            final Bounds box = new Bounds(new Spot((random.nextDouble() - 0.5) * wide, random.nextDouble() * 300_000,
                    (random.nextDouble() - 0.5) * wide), one % 50 == 0 ? 50_000 : 600);
            all.put(one, box);
            squares.entered(one, box);
        }
    }

    private void asEachByItself() {
        for (final double reach : new double[] {0, 5_000, 100_000, 2_000_000, Double.POSITIVE_INFINITY}) {
            for (int time = 0; time < 5; time++) {
                final Region region = new Around(new Spot((random.nextDouble() - 0.5) * 1_500_000, 0, (random
                        .nextDouble() - 0.5) * 1_500_000), reach);
                final Set<Integer> each = all.entrySet().stream().filter(one -> region.lying(one.getValue())
                        != Lying.OUT).map(Map.Entry::getKey).collect(Collectors.toSet());
                final List<Integer> found = squares.within(region);
                assertEquals(each, new HashSet<>(found), region.toString());
                assertEquals(each.size(), found.size(), "each once: " + region);
            }
        }
        assertEquals(all.size(), squares.count());
    }

    @Test
    void itAnswersAsAskingEachByItselfDoesAsThingsComeAndGo() {
        asEachByItself();
        come(0, 3_000);
        asEachByItself();
        for (int one = 0; one < 3_000; one += 3) {
            squares.left(one);
            all.remove(one);
        }
        asEachByItself();
        come(3_000, 500);
        asEachByItself();
        List.copyOf(all.keySet()).forEach(squares::left);
        all.clear();
        asEachByItself();
        come(5_000, 20);
        asEachByItself();
    }

    @Test
    void fewBoxesAreLookedAtHoweverMuchIsWithin() {
        come(0, 10_000);
        final Counting most = new Counting(new Around(new Spot(0, 0, 0), 600_000));
        final int within = squares.within(most).size();
        assertTrue(within > 5_000, "more than half of it all: " + within);
        assertTrue(most.asked < within / 5, "and few looked at for it: " + most.asked);
    }

    @Test
    void manyThingsOnOneSpotAreHadAndSoIsWhatIsFarAboveOrBelow() {
        for (int one = 0; one < 100; one++) {
            squares.entered(one, new Bounds(new Spot(50, one * 10_000 - 500_000, 50), 10));
        }
        assertEquals(100, squares.within(new Around(new Spot(0, 0, 0), 100)).size());
        assertEquals(0, squares.within(new Around(new Spot(1_000, 0, 0), 100)).size());
    }

    @Test
    void whatIsLargerThanAllThereWasAndWhatLiesOnAnEdgeComeAndGoAsAnyDo() {
        // a thing ten kilometres across first, then things on a grid whose lines are the squares' own edges
        all.put(0, new Bounds(new Spot(1_000, 0, 1_000), 500_000));
        for (int across = -8; across <= 8; across++) {
            for (int along = -8; along <= 8; along++) {
                all.put(all.size(), new Bounds(new Spot(across * 100_000, 0, along * 100_000), 100));
            }
        }
        all.forEach(squares::entered);
        asEachByItself();
        for (final int one : List.copyOf(all.keySet())) {
            squares.left(one);
            all.remove(one);
            if (one % 40 == 0) {
                asEachByItself();
            }
        }
        asEachByItself();
    }

    @Test
    void aThingIsHereOnceOrNotAtAll() {
        final Bounds box = new Bounds(new Spot(0, 0, 0), 10);
        squares.entered(1, box);
        assertThrows(IllegalArgumentException.class, () -> squares.entered(1, box));
        assertThrows(IllegalArgumentException.class, () -> squares.left(2));
        squares.left(1);
        assertThrows(IllegalArgumentException.class, () -> squares.left(1));
    }
}
