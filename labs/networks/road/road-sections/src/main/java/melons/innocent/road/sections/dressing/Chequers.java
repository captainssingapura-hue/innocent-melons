package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A line of chequers painted across all of a road, as where a race begins and ends: every other square white.
 *
 * @param at     how far along the section it begins, in centimetres
 * @param square how large about a square is, as many of them across as go into the road's breadth
 * @param rows   how many rows of them there are, one after another along the road
 */
public record Chequers(double at, double square, int rows) implements Scalar {

    public Chequers {
        if (!(at >= 0 && square > 0 && rows > 0)) {
            throw new IllegalArgumentException("chequers are some way large, in some rows: " + at + ", " + square
                    + ", " + rows);
        }
    }

    /** How far along the section it ends. */
    public double to() {
        return at + rows * square;
    }
}
