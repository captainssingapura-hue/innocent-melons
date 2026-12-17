package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * What lies across a carriageway as it is made from a map: its line is its edge by the median, its right where traffic
 * keeps left; its lanes out from there, and a shoulder at either side. A lane more is added on the side away from it.
 * In centimetres, the widths our estimates: a map says how many lanes there are and not how wide.
 *
 * @param keeps which side traffic keeps to
 * @param outer how wide the shoulder away from the median is
 */
public record Carriageways(Side keeps, double outer) implements StatelessFunctionalObject {

    /** How wide a lane is, and the shoulders by the median and on the other side. */
    public static final double LANE = 350;
    private static final double INNER = 50;
    private static final double OUTER = 250;
    /** The same of a street: no more than its edge line has. */
    private static final double EDGE = 50;

    public Carriageways {
        Objects.requireNonNull(keeps, "keeps");
    }

    /** An expressway's or a slip road's where traffic keeps left, as roads are made from a map ({@link Maker}). */
    public Carriageways() {
        this(Side.LEFT, OUTER);
    }

    /** Those of a road {@code asked} for as that. */
    public Carriageways(final Side keeps, final CommonRoad asked) {
        this(keeps, asked instanceof CommonRoad.Expressway || asked instanceof CommonRoad.Slip ? OUTER : EDGE);
    }

    /** How wide the shoulder away from the median is of a road laid so, the last of its strips or the first. */
    double outer(final Section section) {
        return keeps == Side.LEFT ? section.laid().getFirst().wide() : section.laid().getLast().wide();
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
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(outer)));
        for (int k = most; k >= 1; k--) {
            laid.add(new Laid(k <= lanes ? LANE : 0));
        }
        laid.add(new Laid(INNER));
        return keeps == Side.LEFT ? laid : laid.reversed();
    }

    /** How wide it is where it has {@code lanes} lanes, its shoulders with them. */
    public double wide(final int lanes) {
        return outer + lanes * LANE + INNER;
    }

    /** How far its line is from the middle of {@code lanes} lanes, towards the median. */
    public double beside(final int lanes) {
        return INNER + lanes * LANE / 2;
    }
}
