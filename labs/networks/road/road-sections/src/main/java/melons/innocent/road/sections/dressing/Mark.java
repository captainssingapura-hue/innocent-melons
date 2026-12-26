package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * A line painted along a road.
 *
 * @param wide   how wide it is, in centimetres
 * @param stroke how long each stroke of it is; nothing, where it is unbroken
 * @param gap    and each gap between two
 * @param paint  its colour
 */
public record Mark(double wide, double stroke, double gap, Paint paint) implements Scalar {

    /** What lines are painted in. */
    public enum Paint {
        WHITE, YELLOW
    }

    public Mark {
        Objects.requireNonNull(paint, "paint");
        if (!(wide > 0) || !(stroke >= 0) || !(gap >= 0) || stroke > 0 != gap > 0) {
            throw new IllegalArgumentException("a line is some way wide, and has strokes and gaps or neither: " + wide
                    + ", " + stroke + ", " + gap);
        }
    }

    /** An unbroken one. */
    public Mark(final double wide, final Paint paint) {
        this(wide, 0, 0, paint);
    }

    public boolean broken() {
        return stroke > 0;
    }

    /** The same in another colour. */
    public Mark in(final Paint other) {
        return new Mark(wide, stroke, gap, other);
    }
}
