package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;

/**
 * A line known on the ground: a run's, drawn down its middle. In metres east and north of wherever its place has its
 * middle.
 *
 * @param name  what it is called
 * @param east  each of its points, how far east
 * @param north each of its points, how far north
 */
public record Traced(String name, double[] east, double[] north) {

    /** A spot along a line, and which way the line goes there, a unit. */
    public record Along(double east, double north, double goingEast, double goingNorth) {
    }

    public Traced {
        if (east.length != north.length || east.length < 2) {
            throw new IllegalArgumentException("a line has two points at least: " + name);
        }
    }

    /** Spots along it, one every {@code apart} metres. */
    public List<Along> every(final double apart) {
        final List<Along> spots = new ArrayList<>();
        for (int at = 1; at < east.length; at++) {
            final double run = Math.hypot(east[at] - east[at - 1], north[at] - north[at - 1]);
            for (double far = 0; far < run; far += apart) {
                spots.add(new Along(east[at - 1] + (east[at] - east[at - 1]) * far / run, north[at - 1]
                        + (north[at] - north[at - 1]) * far / run, (east[at] - east[at - 1]) / run,
                        (north[at] - north[at - 1]) / run));
            }
        }
        return spots;
    }
}
