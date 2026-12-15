package melons.innocent.road.tracing;

import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Roads made up, known again from places along them: one of a straight and two curves, found with as many pieces and
 * their radii near what they were; a straight found straight; and a long one, gone along stretch by stretch, passed
 * near all the way though its places were a little out; and a short link made to meet both its ends.
 */
class TracerTest {

    private static final double WITHIN = 100;

    private final Design design = new Design(80, 1_000);
    private final Easing easing = (before, after) -> before == after ? 0 : new Spiral(new Curvature(Math.min(before,
            after)), new Curvature(Math.max(before, after))).length(design);
    private final Tracer tracer = new Tracer(easing, WITHIN);

    @Test
    void aStraightFoundStraight() {
        final Traced traced = tracer.traced(new Trace(List.of(new Trace.Place(0, 0), new Trace.Place(3_000, 4_000),
                new Trace.Place(30_000, 40_000))));
        assertEquals(1, traced.pieces().size());
        assertEquals(new Bend.Straight(), traced.pieces().getFirst().bend());
        assertEquals(50_000, traced.pieces().getFirst().length(), 10);
    }

    @Test
    void aRoadKnownAgainFromPlacesAlongIt() {
        final Arcs road = arcs(new double[] {0, 1.0 / 60_000, -1.0 / 45_000}, new double[] {60_000, 50_000, 40_000});
        final Traced traced = tracer.traced(places(road, 5_000, 0));
        assertEquals(3, traced.pieces().size(), traced.toString());
        assertEquals(60_000, ((Bend.Curve) traced.pieces().get(1).bend()).radius(), 3_000);
        assertEquals(45_000, ((Bend.Curve) traced.pieces().get(2).bend()).radius(), 3_000);
    }

    @Test
    void aLongRoadPassedNearAllTheWayThoughItsPlacesAreALittleOut() {
        final Random random = new Random(5);
        final double[] bends = new double[24];
        final double[] lengths = new double[24];
        for (int k = 0; k < bends.length; k++) {
            bends[k] = k % 2 == 0 ? 0 : (random.nextBoolean() ? 1 : -1) / (40_000 + 80_000 * random.nextDouble());
            lengths[k] = 30_000 + 50_000 * random.nextDouble();
        }
        final Trace trace = places(arcs(bends, lengths), 6_000, 30);
        final Traced traced = tracer.traced(trace);
        final Arcs line = line(traced);
        final double furthest = new Misses(line.line(), trace, trace.stations()).furthest();
        assertTrue(furthest < 2 * WITHIN, "furthest off " + furthest);
        assertTrue(traced.pieces().size() <= 36, "in pieces: " + traced.pieces().size());
    }

    @Test
    void aShortLinkOfTwoPlacesMadeToMeetBothItsFixedEnds() {
        final Fixed start = new Fixed(new Pose(0, 0, 0, 0), 0);
        final Fixed finish = new Fixed(new Pose(1_200, 23_000, 0, 4), 0);
        final Traced traced = tracer.traced(new Trace(List.of(new Trace.Place(0, 0), new Trace.Place(1_200, 23_000))),
                Optional.of(start), Optional.of(finish));
        final double[][] line = line(traced).line();
        final double[] end = line[line.length - 1];
        assertEquals(0, Math.hypot(end[0] - 1_200, end[1] - 23_000), 20, traced.toString());
        assertEquals(4, Math.toDegrees(end[2]), 0.1);
    }

    private Arcs line(final Traced traced) {
        return new Arcs(new double[] {traced.start().x(), traced.start().z(), Math.toRadians(traced.start().heading())},
                traced.pieces().stream().mapToDouble(p -> p.bend().curvature()).toArray(),
                traced.pieces().stream().mapToDouble(Traced.Piece::length).toArray(),
                new boolean[traced.pieces().size()], easing);
    }

    private Arcs arcs(final double[] bends, final double[] lengths) {
        return new Arcs(new double[] {0, 0, 0.3}, bends, lengths, new boolean[bends.length], easing);
    }

    /** Places along a line, so far apart, each out by up to {@code out}. */
    private Trace places(final Arcs arcs, final double apart, final double out) {
        final Random random = new Random(11);
        final List<Trace.Place> places = new ArrayList<>();
        double next = 0;
        for (final double[] at : arcs.line()) {
            if (at[3] >= next) {
                places.add(new Trace.Place(at[0] + out * (2 * random.nextDouble() - 1),
                        at[1] + out * (2 * random.nextDouble() - 1)));
                next += apart;
            }
        }
        return new Trace(places);
    }
}
