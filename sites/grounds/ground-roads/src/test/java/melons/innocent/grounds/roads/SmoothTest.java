package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Trench;
import melons.innocent.grounds.works.Stretch;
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
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road that goes from a straight into a steeply banked bend, laid: whoever is on it is on the very bend it is
 * specified as, over no joins, and what is seen of it is within a finger's breadth of that.
 */
class SmoothTest {

    /** Level ground. */
    private record Level() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private static final double WIDE = 1_000;
    /** A centimetre, which what is seen may be off the road by, and as much as may be lost between two places more. */
    private static final double SEEN = 1.3;

    private final Lanes lanes = new Lanes(2, 450, 50);
    private final PlainWorks road = new PlainWorks(new PlainSection("a banked bend", new End(new Pose(0, 0, 200, 40),
            new Grade(0), new Crossfall(-3), new Curvature(0), lanes), new Line(List.of(new Step(4_000, 0), new Step(
                    6_000, -1.0 / 10_000), new Step(4_000, -1.0 / 10_000)), List.of(new Step(14_000, 1)), List.of(
                            new Step(4_000, -3), new Step(6_000, -45))), lanes));

    private Stretch.Body laid() {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 4), new Sides.Side(0.667, 12))));
        final Earthwork bank = new Earthwork("a bank", List.of(new Part("a banked bend", 0, 140)), Optional.empty(),
                sides, sides, 4);
        return new LaidRoad(bank, List.of(new LaidRoad.Of(road.spec(), new Dressing())), 0).on(new Relief(new Level(),
                400_000, 400_000, 100_000, 1_000)).laid().getFirst().body();
    }

    private Spot on(final double along, final double share) {
        final List<List<Pose>> sides = road.sides(1, along, along + 1);
        final Pose left = sides.get(0).getFirst();
        final Pose right = sides.get(1).getFirst();
        return new Spot(left.x(), left.up(), left.z()).times(1 - share).plus(new Spot(right.x(), right.up(), right.z())
                .times(share));
    }

    /** How far a spot is over the solid, as whoever goes on it is told: by the nearest of its lengths. */
    private Form.Off off(final Stretch.Body body, final Spot spot) {
        Form.Off nearest = new Form.Off(Double.POSITIVE_INFINITY, new Spot(0, 1, 0));
        for (final Umbrella.Fitted one : body.solid().lengths()) {
            final Form.Off off = one.umbrella().form().orElseThrow().off(one.stands().inward(spot.minus(body.at())));
            nearest = off.far() < nearest.far() ? new Form.Off(off.far(), one.stands().turned().turned(off.out()))
                    : nearest;
        }
        return nearest;
    }

    @Test
    void whoeverIsOnItIsOnTheVeryBend() {
        final Stretch.Body body = laid();
        for (double s = 50; s < road.length() - 50; s += 47) {
            for (final double share : new double[] {0.1, 0.5, 0.9}) {
                final Spot top = on(s, share);
                final Form.Off off = off(body, top.plus(new Spot(0, 20, 0)));
                // straight to it, which is less than straight down where it leans
                assertEquals(20 * off.out().up(), off.far(), 0.02, s + " along");
                assertEquals(0, off(body, top).far(), 0.02, s + " along");
            }
        }
    }

    @Test
    void whatIsSeenOfItIsNearlyThatAndItIsToldNoMoreFinelyThanThatTakes() {
        final Stretch.Body body = laid();
        final List<Flat> seen = body.faces().sheets().getFirst().patches().stream().map(patch -> new Flat(patch
                .corners().stream().map(corner -> corner.plus(body.at())).distinct().toList())).toList();
        final Trench pavement = new Trench(seen);
        for (double s = 50; s < road.length() - 50; s += 47) {
            for (final double share : new double[] {0.1, 0.5, 0.9}) {
                final Spot top = on(s, share);
                assertEquals(top.up(), pavement.high(top.across(), top.along()), SEEN, s + " along");
            }
        }
        // on the straight and level of it, it is in pieces as long as they are ever
        final Spot begins = on(0, 0);
        assertTrue(seen.stream().filter(flat -> flat.corners().stream().allMatch(corner -> corner.minus(begins).length()
                < 4_000 - WIDE)).allMatch(flat -> flat.round().most().minus(flat.round().least()).length() > 400));
    }
}
