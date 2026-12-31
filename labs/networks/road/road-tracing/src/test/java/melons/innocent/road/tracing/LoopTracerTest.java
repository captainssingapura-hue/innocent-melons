package melons.innocent.road.tracing;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A trace that comes round made into a road round: near all its places, of few pieces, and closing on itself. */
class LoopTracerTest {

    private static final double WITHIN = 150;
    /** An oval, its long sides 400 m and its ends half circles of 100 m, gone round to the right. */
    private static final double SIDE = 40_000;
    private static final double RADIUS = 10_000;

    /** It as a hand would draw it, a place every 10 m in its bends, each up to {@code off} out. */
    private Trace oval(final double off) {
        final List<Trace.Place> places = new ArrayList<>(List.of(new Trace.Place(0, 0), new Trace.Place(0, SIDE)));
        for (int k = 1; k < 32; k++) {
            final double round = Math.PI * k / 32;
            final double out = RADIUS + off * Math.sin(7.0 * k);
            places.add(new Trace.Place(RADIUS - out * Math.cos(round), SIDE + out * Math.sin(round)));
        }
        places.addAll(List.of(new Trace.Place(2 * RADIUS, SIDE), new Trace.Place(2 * RADIUS, 0)));
        for (int k = 1; k < 32; k++) {
            final double round = Math.PI * k / 32;
            final double out = RADIUS + off * Math.sin(5.0 * k);
            places.add(new Trace.Place(RADIUS + out * Math.cos(round), -out * Math.sin(round)));
        }
        return new Trace(places);
    }

    private Loop traced(final double off) {
        return new LoopTracer(WITHIN, 2e7).traced(new Beside(oval(off)).left(0));
    }

    @Test
    void itComesRoundToWhereItBeganAndHeadsAsItDid() {
        final Loop loop = traced(60);
        final Loop.At round = loop.round();
        assertEquals(loop.x(), round.x(), 0.01);
        assertEquals(loop.z(), round.z(), 0.01);
        assertEquals(loop.heading() + 2 * Math.PI, round.heading(), 1e-7);
    }

    @Test
    void itPassesEveryPlaceAndIsAsLongAsWhatWasDrawn() {
        final Loop loop = traced(60);
        final List<Loop.At> along = loop.places((int) (loop.length() / 20));
        for (final Trace.Place place : oval(60).places()) {
            final double off = along.stream().mapToDouble(at -> Math.hypot(at.x() - place.x(), at.z() - place.z()))
                    .min().orElseThrow();
            assertTrue(off < WITHIN + 20, place + " is " + off + " off");
        }
        assertEquals(2 * SIDE + 2 * Math.PI * RADIUS, loop.length(), 300);
    }

    @Test
    void itIsOfFewPiecesThatBendAsWhatWasDrawnDoes() {
        final Loop loop = traced(60);
        assertTrue(loop.anchors().size() <= 14, loop.anchors().size() + " places");
        assertEquals(0, loop.anchors().getFirst().bend());
        // all of it to the right, but for what a hand's twitching makes of it
        assertTrue(loop.anchors().stream().allMatch(one -> one.bend() > -1.0 / 100_000), loop.anchors().toString());
        assertTrue(loop.anchors().stream().allMatch(one -> one.bend() < 1.5 / RADIUS), loop.anchors().toString());
    }

    @Test
    void whatIsBesideATraceIsAsFarOffAllTheWay() {
        final Trace left = new Beside(oval(0)).left(750);
        for (final Trace.Place place : left.places()) {
            final double z = Math.max(0, Math.max(-place.z(), place.z() - SIDE));
            assertEquals(RADIUS + 750, Math.hypot(place.x() - RADIUS, z), 10, place.toString());
        }
    }

    @Test
    void whereATraceGoesBackOnItselfThatIsLeftOut() {
        final List<Trace.Place> places = new ArrayList<>(oval(0).places());
        places.add(2, new Trace.Place(0, SIDE + 600));
        places.add(3, new Trace.Place(0, SIDE + 200));
        final Trace beside = new Beside(new Trace(places)).left(750);
        assertTrue(beside.places().stream().allMatch(one -> one.x() > -1_000 && one.x() < 2 * RADIUS + 1_000));
        assertTrue(beside.length() < 2 * SIDE + 2 * Math.PI * (RADIUS + 750) + 100, "it is " + beside.length());
    }
}
