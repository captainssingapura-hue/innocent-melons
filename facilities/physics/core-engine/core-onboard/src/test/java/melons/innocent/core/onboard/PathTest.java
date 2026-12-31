package melons.innocent.core.onboard;

import java.util.List;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ways to fly over the ground. */
class PathTest {

    private static final double R = 800;

    private double off(final double one, final double other) {
        return Math.abs(Math.IEEEremainder(one - other, 2 * Math.PI));
    }

    @Test
    void theShortestWayBeginsAndEndsAsItIsToAndIsJoinedAllTheWay() {
        final Spot from = new Spot(100, 0, -300);
        for (int k = 0; k < 200; k++) {
            final double heading = k * 0.7;
            final double last = k * 1.9;
            final Spot to = from.plus(new Spot(Math.sin(k), 0, Math.cos(k)).times(20.0 * k));
            Spot at = from;
            double way = heading;
            final List<Piece> pieces = new Shortest(from, heading, to, last, R).pieces();
            for (final Piece piece : pieces) {
                assertEquals(0, piece.from().minus(at).length(), 1e-3);
                assertEquals(0, off(piece.heading(), way), 1e-5);
                assertTrue(Math.abs(piece.bends()) <= 1 / R + 1e-12);
                at = piece.at(piece.far());
                way = piece.heading(piece.far());
            }
            assertEquals(0, at.minus(to).length(), 0.02);
            assertEquals(0, off(way, last), 1e-5);
        }
    }

    @Test
    void howFarAlongAndBesideAPieceASpotIs() {
        for (final double bends : new double[] {0, 1 / R, -1 / R}) {
            final Piece piece = new Piece(new Spot(10, 0, 20), 2, 1_500, bends);
            for (int gone = 0; gone <= 1_500; gone += 100) {
                final double way = piece.heading(gone);
                final Spot right = piece.at(gone).plus(new Spot(Math.cos(way), 0, -Math.sin(way)).times(30));
                assertEquals(gone, piece.gone(right), 1e-6);
                assertEquals(30, piece.beside(right), 1e-6);
            }
        }
    }

    @Test
    void circlesMakeAWayLongerAndAreFlownAllTheWayRoundOneAfterAnother() {
        final Spot at = new Spot(40, 0, -70);
        assertEquals(0, new Rounds(at, 1, R).far(-500).size());
        final Path path = new Path(new Rounds(at, 1, R).far(3 * 2 * Math.PI * R), 0);
        assertEquals(3 * 2 * Math.PI * R, path.all(at), 1e-6);
        Path on = path;
        double left = path.all(at);
        for (double gone = 0; gone < 6 * Math.PI * R; gone += 20) {
            final Spot now = path.pieces().get((int) (gone / Math.PI / R)).at(gone % (Math.PI * R));
            on = on.come(now);
            assertTrue(on.all(now) <= left + 1e-6 && on.all(now) > left - 41, "by " + gone + ": " + on.all(now));
            left = on.all(now);
        }
        assertTrue(on.last());
    }

    @Test
    void aStripIsAsLongAndHighFromEitherEnd() {
        final Airstrip.Use use = new Airstrip.Use(0.07, true, true);
        final Airstrip strip = new Airstrip("Hill", new Spot(0, 100, 0), new Spot(300, 130, 0), 20, use, use);
        final Spot at = new Spot(100, 0, 5);
        assertEquals(100, strip.way(true).beyond(at), 1e-9);
        assertEquals(200, strip.way(false).beyond(at), 1e-9);
        assertEquals(-5, strip.way(true).beside(at), 1e-9);
        assertEquals(5, strip.way(false).beside(at), 1e-9);
        assertEquals(110, strip.way(true).high(100), 1e-9);
        assertEquals(110, strip.way(false).high(200), 1e-9);
        assertEquals("Hill 09", strip.way(true).called());
        assertEquals("Hill 27", strip.way(false).called());
    }
}
