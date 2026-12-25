package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A close-up put on the ground by dots, and an area read from a stroke: a made-up picture, a fifth of a metre a point
 * and north up, with a red, a blue and a green dot at known spots and a ring drawn 60 points out from its middle with
 * a gap in it. The dots are found, the picture lies where it was made to, and the ring comes back as it was drawn.
 */
class PeggedTest {

    private static final int WIDE = 400;
    private static final int HIGH = 300;
    private static final double METRES = 0.2;

    private Picture made(final boolean ringed) {
        final int[] colour = new int[WIDE * HIGH];
        for (int down = 0; down < HIGH; down++) {
            for (int across = 0; across < WIDE; across++) {
                int here = 0xff9aa0a0 + ((across * 7 + down * 13) % 9);
                here = Math.hypot(across - 80, down - 60) < 5 ? 0xffe81010 : here;
                here = Math.hypot(across - 320, down - 90) < 5 ? 0xff1030e8 : here;
                here = Math.hypot(across - 200, down - 250) < 5 ? 0xff108848 : here;
                final double out = Math.hypot(across - 200, down - 150);
                final boolean gap = across > 200 && Math.abs(down - 150) < 8;
                colour[down * WIDE + across] = ringed && Math.abs(out - 60) < 3 && !gap ? 0xfff0e020 : here;
            }
        }
        return new Picture(WIDE, HIGH, colour);
    }

    private Pegged pegged(final List<Dots.Dot> dots) {
        return new Pegged(dots.stream().map(dot -> new Pegged.Peg(dot.across(), dot.down(), dot.across() * METRES,
                -dot.down() * METRES)).toList());
    }

    @Test
    void theThreeDotsAreFoundAtTheirMiddles() {
        final List<Dots.Dot> dots = new Dots(made(false)).all();
        assertEquals(3, dots.size());
        assertEquals(80, dots.get(0).across(), 0.6);
        assertEquals(90, dots.get(1).down(), 0.6);
        assertEquals(Dots.Hue.GREEN, dots.get(2).hue());
    }

    @Test
    void thePictureLiesWhereItsDotsPutIt() {
        final Pegged pegged = pegged(new Dots(made(false)).all());
        assertEquals(METRES, pegged.metresAcross(), 1e-6);
        assertEquals(METRES, pegged.metresDown(), 1e-6);
        assertEquals(0, pegged.turned(), 1e-6);
        assertEquals(0, pegged.astray(), 1e-6);
        assertEquals(40, pegged.east(200, 150), 1e-6);
        assertEquals(-30, pegged.north(200, 150), 1e-6);
        assertThrows(IllegalArgumentException.class, () -> new Pegged(List.of(new Pegged.Peg(0, 0, 0, 0),
                new Pegged.Peg(1, 1, 1, 1), new Pegged.Peg(2, 2, 2, 2))).east(0, 0));
    }

    @Test
    void theRingComesBackAsItWasDrawnItsGapCarriedAcross() {
        final List<double[]> outline = new Stroke(made(false), made(true)).outline(72);
        assertEquals(72, outline.size());
        for (final double[] corner : outline) {
            assertEquals(60, Math.hypot(corner[0] - 200, corner[1] - 150), 4);
        }
        assertTrue(new Stroke(made(false), made(false)).outline(72).isEmpty());
    }
}
