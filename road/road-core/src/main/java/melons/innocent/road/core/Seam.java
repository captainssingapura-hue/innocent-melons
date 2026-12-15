package melons.innocent.road.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * A place along a road where one attribute changes from one value to another, its transition laid half before the place
 * and half after.
 *
 * @param at         how far along the road it is, in centimetres
 * @param transition the change, from its lower value to its higher
 * @param rising     whether it is gone along from its lower value to its higher, or the other way
 * @param length     how long it is laid, in centimetres; nothing, all at once
 * @param <A>        the attribute
 */
public record Seam<A extends RoadProfileAttribute<A>>(double at, RoadTransition<A> transition, boolean rising,
                                                      double length) implements Scalar {

    public Seam {
        Objects.requireNonNull(transition, "transition");
        if (!Double.isFinite(at) || !(length >= 0) || !Double.isFinite(length)) {
            throw new IllegalArgumentException("a seam at some place, some way long: " + at + ", " + length);
        }
    }

    /** Where it begins. */
    public double begins() {
        return at - length / 2;
    }

    /** Where it ends. */
    public double ends() {
        return at + length / 2;
    }

    /** The attribute's value {@code s} along the road, within it. */
    A value(final double s) {
        final double gone = length == 0 ? s < at ? 0 : 1 : Math.clamp((s - begins()) / length, 0, 1);
        return transition.at(rising ? gone : 1 - gone);
    }
}
