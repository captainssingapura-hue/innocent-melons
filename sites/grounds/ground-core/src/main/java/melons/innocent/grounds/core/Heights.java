package melons.innocent.grounds.core;

import java.util.function.DoubleBinaryOperator;
import java.util.List;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * A land's shape said by heights had from elsewhere, as measured ones are: how high it is at any spot, in centimetres
 * over its own lowest level, and what covers it there.
 */
public interface Heights extends Scalar {

    /** How high the land is at the spot so far across and along from its middle. */
    double high(double across, double along);

    /** What covers the land where it is so high and faces so much upward, of one. */
    Ground cover(double high, double upward);

    /**
     * What covers the land at a spot of it, so far across and along, where it is so high and faces so much upward:
     * as {@link #cover(double, double)} says of anywhere so high and steep, unless the heights know what lies at
     * the very spot.
     */
    default Ground cover(final double across, final double along, final double high, final double upward) {
        return cover(high, upward);
    }

    /**
     * {@code covers}, of the rock the land is of: whoever says where rock and its scree lie need not know what rock it
     * is, and says ROCK and SCREE; here they are of that rock. As it is, unless the heights know their rock.
     */
    default Ground ofItsRock(final Ground covers) {
        return covers;
    }

    /**
     * What lies on the ground of a wood at a spot, under its trees: snow, or litter with nothing green growing on it.
     * The wood is a wood still, seen from over it, and this is what is under the feet in it. Its own floor, unless the
     * heights say otherwise.
     */
    default Ground beneath(final double across, final double along, final double high, final double upward) {
        return Ground.FOREST;
    }

    /** Whether water covers the land at a spot, so that nothing lies on the ground there: not, unless they say so. */
    default boolean wet(final double across, final double along, final double high, final double upward) {
        return false;
    }

    /**
     * Still water the heights know of that no bed is dug for, as sheets lying where {@code high} says the land is:
     * none, unless the heights say so.
     */
    default List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return List.of();
    }

    /** The lakes whose beds are in the heights themselves, where there are any: none, unless the heights say so. */
    default Optional<Lakes> lakes() {
        return Optional.empty();
    }

    /**
     * The houses the heights know to stand on the land, each a stand-in where {@code high} says the land is: none,
     * unless the heights say so.
     */
    default List<Housed> houses(final DoubleBinaryOperator high) {
        return List.of();
    }

    /**
     * The houses whose middles are within {@code reach} of a spot, across or along: the very ones {@link #houses} gives
     * there, worked out for that ground alone, so whoever goes about among them need keep no list of all.
     */
    default List<Housed> houses(final double across, final double along, final double reach,
                                final DoubleBinaryOperator high) {
        return List.of();
    }

    /**
     * What the heights know to grow on the land, as stand-ins where {@code high} says the land is: nothing, unless
     * the heights say so.
     */
    default List<Grown> grown(final DoubleBinaryOperator high) {
        return List.of();
    }

    /** Whether the heights know anything to grow on the land: not, unless they say so. */
    default boolean grows() {
        return false;
    }

    /**
     * What grows within {@code reach} of a spot, across or along: the very things {@link #grown} gives there, worked
     * out for that ground alone, so whoever goes about among them need keep no list of all.
     */
    default List<Grown> grown(final double across, final double along, final double reach,
                              final DoubleBinaryOperator high) {
        return List.of();
    }

    /**
     * The land's woods, where the heights know how high their trees are: whoever draws the land draws those with it,
     * and the trees among what {@link #grown} tells are the very same. Else nothing, and a wood is what covers the
     * ground, with its trees only where they are told one by one.
     */
    default Optional<Woods> woods() {
        return Optional.empty();
    }

    /**
     * How far apart the points of the land as it is drawn and walked are at the finest, where the points of its shape
     * are {@code usual} apart: as far apart, unless the heights say they are made finer.
     */
    default double apart(final double usual) {
        return usual;
    }

    /**
     * How high the foot of the land is, where it is a block with a level one, as a piece cut out and shown by itself
     * is: its cut faces go down to there and nothing of it is drawn lower. Most have none, their edge being nowhere
     * anybody looks from.
     */
    default Optional<Double> foot() {
        return Optional.empty();
    }

    /**
     * Which way the land faces at a spot, where the heights know it of themselves, as smooth heights do; else
     * nothing, and whoever draws the land reckons it from the points round the spot.
     */
    default Optional<Spot> faces(final double across, final double along) {
        return Optional.empty();
    }
}
