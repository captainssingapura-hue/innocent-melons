package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lines of equal height on a made-up land: a slope rising a metre a square to the east has an upright line to each
 * whole height, and a round hill has rings whose every piece is as far from its top as its height says.
 */
class ContoursTest {

    @Test
    void anEvenSlopeHasAnUprightLineToEachHeight() {
        final double[] high = new double[6 * 4];
        for (int at = 0; at < high.length; at++) {
            high[at] = at % 6 + 0.5;
        }
        final List<Contours.Piece> pieces = new Contours(6, 4, high).every(1);
        assertEquals(5 * 3, pieces.size());
        for (final Contours.Piece piece : pieces) {
            assertEquals(piece.level() - 0.5, piece.fromAcross(), 1e-9);
            assertEquals(piece.fromAcross(), piece.toAcross(), 1e-9);
        }
    }

    @Test
    void aRoundHillHasRings() {
        final int side = 41;
        final double[] high = new double[side * side];
        for (int at = 0; at < high.length; at++) {
            high[at] = 100 - Math.hypot(at % side - 20, at / side - 20) * 5;
        }
        final List<Contours.Piece> pieces = new Contours(side, side, high).every(25);
        assertTrue(pieces.size() > 40);
        for (final Contours.Piece piece : pieces) {
            assertEquals((100 - piece.level()) / 5, Math.hypot(piece.fromAcross() - 20, piece.fromDown() - 20), 0.2);
        }
    }
}
