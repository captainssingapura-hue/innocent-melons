package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The lines along a road's lanes, and what is painted across them.
 *
 * @param left    along the outermost lane's left edge, the way the road goes, and within the lane; or none
 * @param between between two lanes; or none
 * @param right   along the outermost lane's right edge, and within it; or none
 * @param across  the chequers across it all, over which none of the lines go
 */
public record Marks(Optional<Mark> left, Optional<Mark> between, Optional<Mark> right, List<Chequers> across)
        implements Scalar {

    public Marks {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(between, "between");
        Objects.requireNonNull(right, "right");
        across = List.copyOf(across);
    }

    /** With nothing across it. */
    public Marks(final Optional<Mark> left, final Optional<Mark> between, final Optional<Mark> right) {
        this(left, between, right, List.of());
    }

    /** None. */
    public Marks() {
        this(Optional.empty(), Optional.empty(), Optional.empty());
    }

    /** The same but for what is between its lanes. */
    public Marks between(final Mark other) {
        return new Marks(left, Optional.of(other), right, across);
    }

    /** The same but for its left edge. */
    public Marks left(final Mark other) {
        return new Marks(Optional.of(other), between, right, across);
    }

    /** The same but for its right edge. */
    public Marks right(final Mark other) {
        return new Marks(left, between, Optional.of(other), across);
    }

    /** The same with {@code other} across it. */
    public Marks across(final Chequers other) {
        return new Marks(left, between, right, List.of(other));
    }
}
