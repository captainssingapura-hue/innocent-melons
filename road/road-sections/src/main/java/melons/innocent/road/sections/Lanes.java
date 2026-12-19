package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Collections;
import java.util.List;

/**
 * What lies across a road at an end of a section, from its left edge to its right, the way its traffic goes: a
 * shoulder, its lanes and a shoulder. In centimetres.
 *
 * @param left  how wide the shoulder on the left is
 * @param wide  how wide each lane is, from the left
 * @param right how wide the shoulder on the right is
 */
public record Lanes(double left, List<Double> wide, double right) implements Scalar {

    public Lanes {
        wide = List.copyOf(wide);
        if (!(left >= 0) || !(right >= 0) || wide.isEmpty() || wide.stream().anyMatch(lane -> !(lane > 0))) {
            throw new IllegalArgumentException("lanes, each some way wide, between shoulders: " + left + ", " + wide
                    + ", " + right);
        }
    }

    /** {@code count} lanes, each {@code wide}, a shoulder {@code shoulder} wide either side. */
    public Lanes(final int count, final double wide, final double shoulder) {
        this(shoulder, Collections.nCopies(count, wide), shoulder);
    }

    /** How many lanes there are. */
    public int count() {
        return wide.size();
    }

    /** How far from the left edge the line right of the {@code k}th lane is: of none, right of the shoulder. */
    public double line(final int k) {
        double line = left;
        for (int j = 0; j < k; j++) {
            line += wide.get(j);
        }
        return line;
    }

    /** How far from the left edge the middle of the {@code k}th lane is, the first 1. */
    public double middle(final int k) {
        return (line(k - 1) + line(k)) / 2;
    }

    /** How wide it all is. */
    public double width() {
        return line(count()) + right;
    }

    /** The same, as it lies going the other way. */
    public Lanes reversed() {
        return new Lanes(right, wide.reversed(), left);
    }
}
