package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * The shape of a tile across its length, as an arc: how far each face of the clay is from the arc's middle, how far
 * round it goes, and how it lies on another just like it. All of how tiles lap is worked out from here.
 */
public record Arc(SmallTile tile) implements Scalar {

    /** So little that two tiles are left apart where they would otherwise just touch, in centimetres. */
    private static final double HAIR = 0.02;

    /** How far the clay's hollow face is from the arc's middle. */
    public double inner() {
        return (tile.wide() * tile.wide() / 4 + tile.rise() * tile.rise()) / (2 * tile.rise());
    }

    /** How far its other face is. */
    public double outer() {
        return inner() + tile.thick();
    }

    /** How far round it goes each way from its middle line, in radians. */
    public double half() {
        return Math.asin(tile.wide() / 2 / inner());
    }

    /** How far its outermost edge is from its middle line. */
    double reach() {
        return outer() * Math.sin(half());
    }

    /**
     * How far off the tile under it a tile lies that is nested in it or on it, square to the two: both being one arc
     * they touch at their edges, and have a little room between them over the middle.
     */
    double lift() {
        final double over = Math.cos(half());
        final double clay = outer() * outer() - inner() * inner();
        final double pans = outer() * over - Math.sqrt(outer() * outer() * over * over - clay);
        final double covers = Math.sqrt(inner() * inner() * over * over + clay) - inner() * over;
        return Math.max(pans, covers) + HAIR;
    }

    /**
     * How high the middle of a cover's arc is that rests on two pans whose middles are {@code apart}, over the lowest
     * of the pans' undersides: its edges in their hollows, theirs under its own.
     */
    double rests(final double apart) {
        final double across = apart / 2 - tile.wide() / 2;
        final double further = apart / 2 - reach();
        final double over = Math.cos(half());
        return outer() + HAIR + Math.max(-Math.sqrt(inner() * inner() - across * across) - inner() * over,
                -Math.sqrt(inner() * inner() - further * further) - outer() * over);
    }
}
