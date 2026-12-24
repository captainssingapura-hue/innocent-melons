package melons.innocent.extended.belts;

import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A flat belt's line: as long as it should be, bent either way, and as far to either side of itself all round. */
class SerpentineTest {

    private final Serpentine two = new Serpentine(List.of(new Serpentine.Wheel(new Spot(0, 0), 5, false),
            new Serpentine.Wheel(new Spot(30, 0), 5, false)));
    private final Serpentine three = new Serpentine(List.of(new Serpentine.Wheel(new Spot(0, 0), 5, false),
            new Serpentine.Wheel(new Spot(15, -2), 3, true), new Serpentine.Wheel(new Spot(30, 0), 5, false)));

    @Test
    void roundTwoAlikeTwiceTheirWayApartAndOnceRoundOne() {
        assertEquals(60 + 10 * Math.PI, two.length(), 1e-9);
        assertEquals(Math.PI, two.wrapped(0), 1e-9);
    }

    @Test
    void furtherRoundBothWithAnIdlerOnItsBack() {
        assertTrue(three.wrapped(0) > Math.PI + 0.2 && three.wrapped(2) > Math.PI + 0.2);
        assertEquals(2 * Math.PI, three.wrapped(0) + three.wrapped(2) - three.wrapped(1), 1e-9, "once round in all");
    }

    @Test
    void itsLineAsLongAndOnEachPulley() {
        for (final Serpentine belt : List.of(two, three)) {
            final List<Spot> line = belt.line(0);
            double length = 0;
            for (int k = 0; k < line.size(); k++) {
                length += line.get(k).distance(line.get((k + 1) % line.size()));
            }
            assertEquals(belt.length(), length, 0.03);
            assertTrue(belt.line(0.3).stream().allMatch(s -> line.stream().mapToDouble(s::distance).min()
                    .orElseThrow() < 0.3 + 1e-9), "its inside as far from its middle all round");
        }
    }

    @Test
    void refusedRoundPulleysInEachOther() {
        final Serpentine none = new Serpentine(List.of(new Serpentine.Wheel(new Spot(0, 0), 5, false),
                new Serpentine.Wheel(new Spot(6, 0), 5, true)));
        assertThrows(IllegalArgumentException.class, none::length);
    }
}
