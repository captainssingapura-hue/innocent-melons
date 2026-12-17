package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * What lies across a carriageway as it is made from a map: its line is its edge by the median, its right where traffic
 * keeps left; its lanes out from there, and a shoulder at either side. A lane more is added on the side away from it.
 * In centimetres, the widths our estimates: a map says how many lanes there are and not how wide.
 *
 * @param keeps which side traffic keeps to
 */
public record Carriageways(Side keeps) implements StatelessFunctionalObject {

    /** How wide a lane is, and the shoulders by the median and on the other side. */
    public static final double LANE = 350;
    private static final double INNER = 50;
    private static final double OUTER = 250;

    public Carriageways {
        Objects.requireNonNull(keeps, "keeps");
    }

    /** Where traffic keeps left, as roads are made from a map ({@link Maker}). */
    public Carriageways() {
        this(Side.LEFT);
    }

    /** Its strips, left to right, where it has {@code most} lanes at its widest. */
    public Strips strips(final int most) {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("outer shoulder")));
        for (int k = most; k >= 1; k--) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        strips.add(new Strip.Shoulder("inner shoulder"));
        return keeps == Side.LEFT ? new Strips(strips, strips.size()) : new Strips(strips.reversed(), 0);
    }

    /** Them laid where it has {@code lanes} lanes of its {@code most}. */
    public List<Laid> laid(final int lanes, final int most) {
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(OUTER)));
        for (int k = most; k >= 1; k--) {
            laid.add(new Laid(k <= lanes ? LANE : 0));
        }
        laid.add(new Laid(INNER));
        return keeps == Side.LEFT ? laid : laid.reversed();
    }

    /** How wide it is where it has {@code lanes} lanes, its shoulders with them. */
    public double wide(final int lanes) {
        return OUTER + lanes * LANE + INNER;
    }

    /** How far its line is from the middle of {@code lanes} lanes, towards the median. */
    public double beside(final int lanes) {
        return INNER + lanes * LANE / 2;
    }
}
