package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A road that winds and climbs, told ever more coarsely: in fewer pieces, and never further off itself than asked. */
class FinenessTest {

    private static final double[] OFF = {5, 25, 100, 400};
    /** How much is lost between the places it is looked at. */
    private static final double HAIR = 1.1;

    private final Lanes lanes = new Lanes(2, 350, 50);
    /** A straight, a bend to the right, one straight on from that to the left, and a straight; up, and down again. */
    private final PlainSection road = new PlainSection("a winding road", new End(new Pose(0, 0, 10_000, 40), new Grade(
            0), new Crossfall(-2), new Curvature(0), lanes), new Line(List.of(new Step(20_000, 0), new Step(4_000,
                    1.0 / 8_000), new Step(8_000, 1.0 / 8_000), new Step(8_000, -1.0 / 8_000), new Step(8_000, -1.0
                            / 8_000), new Step(4_000, 0), new Step(20_000, 0)), List.of(new Step(30_000, 6), new Step(
                                    42_000, -6)), List.of(new Step(24_000, -6), new Step(40_000, 6))), lanes);

    private LaidRoad laid(final double from, final double to) {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 4), new Sides.Side(0.667, 12))));
        return new LaidRoad(new Earthwork("a bank", List.of(new Part(road.name(), from, to)), Optional.empty(), sides,
                sides, 4), List.of(new LaidRoad.Of(road, new Dressing())), 0);
    }

    private Strip told(final Fineness finely) {
        return laid(0, 720).undersides(finely).getFirst();
    }

    /** How far a spot is off a line that is straight from place to place. */
    private double off(final Spot spot, final List<Spot> line) {
        double off = Double.POSITIVE_INFINITY;
        for (int k = 0; k + 1 < line.size(); k++) {
            final Spot way = line.get(k + 1).minus(line.get(k));
            final double share = Math.clamp(spot.minus(line.get(k)).dot(way) / way.dot(way), 0, 1);
            off = Math.min(off, line.get(k).plus(way.times(share)).minus(spot).length());
        }
        return off;
    }

    @Test
    void theMoreItMayBeOffItselfTheFewerPiecesItIsInAndItIsNoFurtherOff() {
        final Strip fine = told(new Fineness());
        int before = fine.left().size();
        assertTrue(before > 720 / 4, "in lengths of four metres at most");
        for (final double off : OFF) {
            final Strip told = told(new Fineness(off));
            assertTrue(told.left().size() < before, told.left().size() + " places, where " + before + " were");
            before = told.left().size();
            assertTrue(fine.left().stream().allMatch(spot -> off(spot, told.left()) < off * HAIR), "its left edge");
            assertTrue(fine.right().stream().allMatch(spot -> off(spot, told.right()) < off * HAIR), "and its right");
        }
        assertTrue(before < 20, "seven hundred metres of it in " + before);
    }

    @Test
    void twoPartsOfItMeetHoweverEitherIsTold() {
        final Strip first = laid(0, 333).undersides(new Fineness(400)).getFirst();
        final Strip next = laid(333, 720).undersides(new Fineness()).getFirst();
        assertEquals(0, first.left().getLast().minus(next.left().getFirst()).length(), 1e-6);
        assertEquals(0, first.right().getLast().minus(next.right().getFirst()).length(), 1e-6);
    }

    @Test
    void whatIsDugForItIsInFewerPiecesFromAfarAndNowhereHigher() {
        final Relief hill = new Relief(new Hill(), 200_000, 200_000, 20_000, 2_500);
        final List<Dug> fine = laid(0, 720).on(hill).dug();
        final List<Dug> far = laid(0, 720).dug(hill, 25);
        assertTrue(far.size() < fine.size() / 2, far.size() + " in place of " + fine.size());
        final Relief near = hill.with(fine);
        final Relief off = hill.with(far);
        final Strip bed = told(new Fineness());
        for (int k = 0; k < bed.left().size(); k++) {
            final Spot middle = bed.left().get(k).plus(bed.right().get(k)).times(0.5);
            final double high = near.high(middle.across(), middle.along());
            final double told = off.high(middle.across(), middle.along());
            assertTrue(told <= high && told > high - 2 * 25 * HAIR, told + " where it is " + high);
        }
    }

    /** Level ground, twenty metres over where the road begins. */
    private record Hill() implements Heights {
        @Override
        public double high(final double across, final double along) {
            return 12_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    @Test
    void whatIsToldNoFurtherOffThanNothingIsNotTold() {
        assertThrows(IllegalArgumentException.class, () -> new Fineness(0));
        assertThrows(IllegalArgumentException.class, () -> new Fineness(1, Double.POSITIVE_INFINITY));
    }
}
