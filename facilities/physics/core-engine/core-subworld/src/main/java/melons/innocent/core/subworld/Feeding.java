package melons.innocent.core.subworld;

/**
 * How a kind of sub-world feeds a kind of engine: given the sub-world, what the engine is to be handed. One is
 * bound to a pair of kinds; it knows both sides, and neither side knows the other.
 *
 * @param <F> what the engine is fed
 */
public interface Feeding<F> {

    /** What the engine is fed of {@code world}. */
    F fed(Inner world);
}
