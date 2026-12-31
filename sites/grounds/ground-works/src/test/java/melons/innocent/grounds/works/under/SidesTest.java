package melons.innocent.grounds.works.under;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A side told at fewer places goes everywhere as it did. */
class SidesTest {

    private Sides.At at(final double along, final double out) {
        return new Sides.At(along, new Sides.Side(1, out), new Sides.Side(0.5, 2 * out));
    }

    @Test
    void whatItGoesOverEvenlyPastIsNotTold() {
        final Sides sides = new Sides(List.of(at(0, 1), at(10, 2), at(20, 3), at(30, 3), at(40, 3), at(50, 7)));
        assertEquals(new Sides(List.of(at(0, 1), at(20, 3), at(40, 3), at(50, 7))), sides.fewer());
        final List<Double> places = List.of(0.0, 500.0, 1_500.0, 2_500.0, 4_200.0, 9_000.0);
        assertEquals(sides.dug(places), sides.fewer().dug(places));
        assertEquals(sides.banked(places), sides.fewer().banked(places));
    }

    @Test
    void oneThatStaysAsItIsIsToldOnce() {
        assertEquals(new Sides(List.of(at(0, 4))), new Sides(List.of(at(0, 4), at(15, 4), at(80, 4))).fewer());
    }
}
