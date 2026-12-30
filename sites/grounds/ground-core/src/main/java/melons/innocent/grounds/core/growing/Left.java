package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Grown;

import java.util.Comparator;

/**
 * What is left at a spot for something to grow in, by whoever has the ground there.
 *
 * @param up    how high the ground is that it would stand on, in centimetres
 * @param under how high whatever is over that begins, which nothing may reach: no end of height, under the open sky;
 *              and no higher than the ground, where nothing is to grow
 * @param woods whether there is earth enough for a tree, or only for what grows low
 */
public record Left(double up, double under, boolean woods) implements Scalar {

    /** How far short of what is over it something that grows has to end, in centimetres. */
    private static final double CLEAR = 100;
    /** Those that leave the least first: nothing; then what grows low only; then the least height for a tree. */
    static final Comparator<Left> LEAST = Comparator.comparingInt(Left::kind).thenComparingDouble(Left::under);

    private int kind() {
        return under <= up ? 0 : woods ? 2 : 1;
    }

    /** How high something may be that stands there. */
    double room() {
        return Math.max(0, under - up - CLEAR);
    }

    /** Whether it lets {@code one} grow there. */
    boolean lets(final Grown one) {
        return (woods || !one.sort().tree()) && one.sort().high() * one.sized() <= room();
    }

    /** As much of it as {@code other} leaves too, on its own ground. */
    Left and(final Left other) {
        return new Left(up, Math.min(under, other.under), woods && other.woods);
    }
}
