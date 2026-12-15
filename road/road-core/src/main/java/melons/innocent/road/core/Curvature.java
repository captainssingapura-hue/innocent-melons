package melons.innocent.road.core;

/**
 * How sharply a road's line bends: one over its radius in centimetres, to the right of its direction of stations above
 * nothing, to the left below it, straight at nothing. Its order runs from sharpest to the left to sharpest to the
 * right. A road falling to the right in a bend to the right is banked into it ({@link Crossfall}).
 *
 * @param value one over the radius, for a centimetre
 */
public record Curvature(double value) implements RoadProfileAttribute<Curvature> {

    public Curvature {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("a road bends by so much, not " + value);
        }
    }

    @Override
    public int compareTo(final Curvature other) {
        return Double.compare(value, other.value);
    }
}
