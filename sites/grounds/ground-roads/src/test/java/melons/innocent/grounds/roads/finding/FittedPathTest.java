package melons.innocent.grounds.roads.finding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

/** Where a path is proposed along a line that a map has, on a hillside with a ledge along it. */
class FittedPathTest {

    private static final double LEDGE = 300;

    /** Two up for three across, but for a level ledge from three metres east of the middle to six. */
    private record Ledged() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 10_000 + (Math.min(across, LEDGE) + Math.max(0, across - 2 * LEDGE)) * 2 / 3;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    /** Level, but for a wall five metres high across it. */
    private record Walled() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return along > 0 ? 1_000 : 500;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.ROCK;
        }
    }

    private Relief land(final Heights heights) {
        return new Relief(heights, 400_000, 400_000, 100_000, 1_000);
    }

    @Test
    void itLiesOnTheLedgeAndNotOnTheSlopeBesideItWhereTheMapHasIt() {
        final List<Spot> line = List.of(new Spot(0, 0, -40_000), new Spot(0, 0, 40_000));
        final List<Spot> fitted = new FittedLine(land(new Ledged()), 600, 0, 0.12).along(line, false);
        fitted.subList(20, fitted.size() - 20).forEach(one -> assertEquals(1.5 * LEDGE, one.across(), 150));
        // and not where it would have to go further than it may
        new FittedLine(land(new Ledged()), 200, 0, 0.12).along(line, false).forEach(one -> assertTrue(Math.abs(one
                .across()) <= 200));
    }

    @Test
    void itClimbsAWallNoSteeperThanItMayAndGoesNoLowerThanItMay() {
        final List<Spot> places = IntStream.range(0, 101).mapToObj(k -> new Spot(0, 0, 100.0 * (k - 50))).toList();
        final List<Double> heights = new FittedHeights(land(new Walled()), 0, 0.25).along(places, 100);
        for (int k = 1; k < heights.size(); k++) {
            assertTrue(heights.get(k) - heights.get(k - 1) <= 25 + 1e-9, "at " + k);
        }
        assertEquals(500, heights.getFirst(), 1e-9);
        assertEquals(1_000, heights.getLast(), 1e-9);
        assertEquals(750, heights.get(50), 13, "as much dug as filled");
        assertTrue(new FittedHeights(land(new Walled()), 620, 0.25).along(places, 100).stream().allMatch(one -> one
                >= 620));
    }

    @Test
    void fewerPlacesTellTheSameLineAndTheSameHeights() {
        final List<Spot> wave = IntStream.range(0, 400).mapToObj(k -> new Spot(1_000 * Math.sin(k / 30.0), 50 * Math
                .cos(k / 11.0), 100.0 * k)).toList();
        final List<Spot> kept = new Fewer(40, 10).of(wave);
        assertTrue(kept.size() < wave.size() / 4, kept.size() + " are kept");
        assertEquals(wave.getFirst(), kept.getFirst());
        assertEquals(wave.getLast(), kept.getLast());
        for (final Spot one : wave) {
            final Spot there = at(kept, one.along());
            assertEquals(one.across(), there.across(), 45);
            assertEquals(one.up(), there.up(), 11);
        }
    }

    /** Where a line that goes north throughout is so far north. */
    private Spot at(final List<Spot> line, final double along) {
        int k = 1;
        while (line.get(k).along() < along) {
            k++;
        }
        final Spot from = line.get(k - 1);
        return from.plus(line.get(k).minus(from).times((along - from.along()) / (line.get(k).along() - from.along())));
    }

    @Test
    void aRingIsDrawnInWhereItBendsTooTightlyAndNowhereElse() {
        // a square of a hundred metres, and out of one side of it a spike and back
        final List<Spot> square = List.of(new Spot(0, 0, 0), new Spot(0, 0, 10_000), new Spot(10_000, 0, 10_000),
                new Spot(10_000, 0, 5_100), new Spot(12_000, 0, 5_000), new Spot(10_000, 0, 4_900), new Spot(10_000, 0,
                        0));
        final List<Spot> round = new Rounded(500, 200).of(square);
        final List<Spot> ring = new ArrayList<>(round);
        ring.addAll(round.subList(0, 2));
        for (int k = 1; k + 1 < ring.size(); k++) {
            final Spot in = ring.get(k).minus(ring.get(k - 1));
            final Spot out = ring.get(k + 1).minus(ring.get(k));
            final double turned = Math.acos(Math.clamp((in.across() * out.across() + in.along() * out.along()) / in
                    .length() / out.length(), -1, 1));
            assertTrue(turned * 500 <= 1.35 * (in.length() + out.length()) / 2, "it bends " + turned + " at " + k);
        }
        assertTrue(round.stream().anyMatch(one -> one.minus(new Spot(0, 0, 5_000)).length() < 101), "a side is moved");
        assertTrue(round.stream().allMatch(one -> one.across() > -1e-6 && one.across() < 12_000), "it goes out");
    }
}
