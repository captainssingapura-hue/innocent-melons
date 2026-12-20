package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;
import java.util.Optional;

/**
 * The lines along a road's lanes.
 *
 * @param left    along the outermost lane's left edge, the way the road goes, and within the lane; or none
 * @param between between two lanes; or none
 * @param right   along the outermost lane's right edge, and within it; or none
 */
public record Marks(Optional<Mark> left, Optional<Mark> between, Optional<Mark> right) implements Scalar {

    public Marks {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(between, "between");
        Objects.requireNonNull(right, "right");
    }

    /** None. */
    public Marks() {
        this(Optional.empty(), Optional.empty(), Optional.empty());
    }

    /** The same but for what is between its lanes. */
    public Marks between(final Mark other) {
        return new Marks(left, Optional.of(other), right);
    }

    /** The same but for its left edge. */
    public Marks left(final Mark other) {
        return new Marks(Optional.of(other), between, right);
    }

    /** The same but for its right edge. */
    public Marks right(final Mark other) {
        return new Marks(left, between, Optional.of(other));
    }
}
