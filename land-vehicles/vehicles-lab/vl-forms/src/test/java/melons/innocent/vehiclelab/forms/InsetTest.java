package melons.innocent.vehiclelab.forms;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** An outline drawn in, and one cut through: each as it would be drawn by hand. */
class InsetTest {

    private static final List<Spot> SQUARE = List.of(new Spot(0, 0), new Spot(10, 0), new Spot(10, 6), new Spot(0, 6));

    @Test
    void eachSideAsFarInAndEachCornerWhereTwoMeet() {
        same(List.of(new Spot(1, 1), new Spot(9, 1), new Spot(9, 5), new Spot(1, 5)), new Inset(SQUARE, 1).drawn());
        final List<Spot> bent = List.of(new Spot(0, 0), new Spot(10, 0), new Spot(10, 6), new Spot(5, 6),
                new Spot(5, 3), new Spot(0, 3));
        same(List.of(new Spot(1, 1), new Spot(9, 1), new Spot(9, 5), new Spot(6, 5), new Spot(6, 2), new Spot(1, 2)),
                new Inset(bent, 1).drawn());
    }

    @Test
    void aRoundDrawnInIsASmallerOne() {
        final double flat = Math.cos(Math.PI / 40);
        for (final Spot spot : new Inset(new Outlines(40).circle(new Spot(2, 3), 8), 1).drawn()) {
            assertEquals(8 - 1 / flat, spot.distance(new Spot(2, 3)), 1e-9);
        }
    }

    @Test
    void nothingDrawnInFromTwoCornersAtOnePlace() {
        final List<Spot> twice = List.of(new Spot(0, 0), new Spot(0, 0), new Spot(3, 0), new Spot(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Inset(twice, 0.1).drawn());
    }

    @Test
    void whatIsLeftOfACutAndNoCornerTwice() {
        same(List.of(new Spot(0, 0), new Spot(10, 0), new Spot(10, 4), new Spot(0, 4)),
                new Trimmed(SQUARE, new Spot(3, 4), new Spot(-2, 0)).left());
        same(SQUARE, new Trimmed(SQUARE, new Spot(3, 6), new Spot(-1, 0)).left());
        assertEquals(List.of(), new Trimmed(SQUARE, new Spot(3, 6), new Spot(1, 0)).left());
    }

    private void same(final List<Spot> meant, final List<Spot> drawn) {
        assertEquals(meant.size(), drawn.size());
        for (int i = 0; i < meant.size(); i++) {
            assertEquals(0, meant.get(i).distance(drawn.get(i)), 1e-9, i + ": " + drawn.get(i));
        }
    }
}
