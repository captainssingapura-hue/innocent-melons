package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A picture pinned to the ground by lines alone: a made-up hill of three runs painted as white strips on dark ground,
 * its middle at a known point and so many metres to a point, with a white patch elsewhere to mislead. The pin is found
 * again, and each run's width measured as it was painted.
 */
class PinningTest {

    private static final int WIDE = 600;
    private static final int HIGH = 400;
    private static final Pin TRUE = new Pin(310, 180, 3.0, 3.1);

    private final List<Traced> lines = List.of(
            new Traced("the long one", new double[] {-400, -100, 300, 600}, new double[] {300, 100, -50, -300}),
            new Traced("the short one", new double[] {-100, -150, -300}, new double[] {100, -150, -400}),
            new Traced("the narrow one", new double[] {300, 500, 520}, new double[] {-50, 50, 250}));
    private final double[] painted = {45, 30, 18};

    private Picture picture() {
        final int[] colour = new int[WIDE * HIGH];
        for (int down = 0; down < HIGH; down++) {
            for (int across = 0; across < WIDE; across++) {
                final double east = TRUE.east(across);
                final double north = TRUE.north(down);
                boolean white = across > 20 && across < 70 && down > 320 && down < 380;
                for (int line = 0; line < lines.size(); line++) {
                    white |= near(lines.get(line), east, north) < painted[line] / 2;
                }
                colour[down * WIDE + across] = white ? 0xfff2f4f6 : 0xff2a3a2c;
            }
        }
        return new Picture(WIDE, HIGH, colour);
    }

    private double near(final Traced line, final double east, final double north) {
        double nearest = Double.MAX_VALUE;
        for (int at = 1; at < line.east().length; at++) {
            final double alongEast = line.east()[at] - line.east()[at - 1];
            final double alongNorth = line.north()[at] - line.north()[at - 1];
            final double share = Math.clamp(((east - line.east()[at - 1]) * alongEast + (north - line.north()[at - 1])
                    * alongNorth) / (alongEast * alongEast + alongNorth * alongNorth), 0, 1);
            nearest = Math.min(nearest, Math.hypot(east - line.east()[at - 1] - share * alongEast, north
                    - line.north()[at - 1] - share * alongNorth));
        }
        return nearest;
    }

    @Test
    void thePinIsFoundFromTheLinesAlone() {
        final Laid laid = new Laid(picture(), new Snow());
        final Pinning.Pinned pinned = new Pinning(laid, lines).pinned();
        assertTrue(pinned.share() > 0.97, "on snow " + pinned.share());
        assertEquals(TRUE.across(), pinned.pin().across(), 3);
        assertEquals(TRUE.down(), pinned.pin().down(), 3);
        assertEquals(TRUE.metresAcross(), pinned.pin().metresAcross(), 0.1);
        assertEquals(TRUE.metresDown(), pinned.pin().metresDown(), 0.1);
    }

    @Test
    void eachRunsWidthIsMeasuredAsItWasPainted() {
        final Measuring measuring = new Measuring(new Laid(picture(), new Snow()), TRUE);
        for (int line = 0; line < lines.size(); line++) {
            final Measured measured = measuring.of(lines.get(line));
            assertEquals(1, measured.share(), 0.02, measured.name());
            assertEquals(painted[line], measured.wide(), 6, measured.name());
        }
    }

    @Test
    void aLineOffTheSnowIsSaidToBeOffIt() {
        final Measured lost = new Measuring(new Laid(picture(), new Snow()), TRUE).of(new Traced("nowhere",
                new double[] {700, 800}, new double[] {300, 350}));
        assertEquals(0, lost.share());
        assertEquals(0, lost.wide());
    }
}
