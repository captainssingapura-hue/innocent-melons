package melons.innocent.core.moves;

/**
 * A pair of feet of a long body, as it is held up: by the surface under it, or, over a gap, by both its sides.
 *
 * @param high how high it is held
 * @param rest how far along the way the body faces its feet are from under it: nothing, where there is a surface under
 *             it; to the nearer side of the gap, where there is not
 */
public record Pair(double high, double rest) {
}
