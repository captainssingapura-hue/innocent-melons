package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;

import java.util.ArrayList;
import java.util.List;

/**
 * What lies across a carriageway as it is built here: traffic keeping left, its line is its right edge, by the median;
 * its lanes out from there, and a shoulder at either side. A lane more is added on its left. In centimetres, the
 * widths our estimates: the map says how many lanes there are and not how wide.
 */
public record Carriageways() implements StatelessFunctionalObject {

    /** How wide a lane is, and the shoulders by the median and on the left. */
    public static final double LANE = 350;
    private static final double INNER = 50;
    private static final double OUTER = 250;

    /** Its strips, left to right, where it has {@code most} lanes at its widest. */
    public Strips strips(final int most) {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("outer shoulder")));
        for (int k = most; k >= 1; k--) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        strips.add(new Strip.Shoulder("inner shoulder"));
        return new Strips(strips, strips.size());
    }

    /** Them laid where it has {@code lanes} lanes of its {@code most}. */
    public List<Laid> laid(final int lanes, final int most) {
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(OUTER)));
        for (int k = most; k >= 1; k--) {
            laid.add(new Laid(k <= lanes ? LANE : 0));
        }
        laid.add(new Laid(INNER));
        return laid;
    }

    /** How wide it is where it has {@code lanes} lanes, its shoulders with them. */
    public double wide(final int lanes) {
        return OUTER + lanes * LANE + INNER;
    }

    /** How far its line is to the right of the middle of {@code lanes} lanes. */
    public double beside(final int lanes) {
        return INNER + lanes * LANE / 2;
    }
}
