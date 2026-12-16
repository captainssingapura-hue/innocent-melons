package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Two roads too near each other at a place of each: which way either is to give way, and by how much between them.
 *
 * @param one     the one
 * @param other   the other
 * @param left    whether the one is to go to its left, away from the other on its right
 * @param wanting how much further apart they are to be
 */
record Between(Place one, Place other, boolean left, double wanting) implements Scalar {

    /** Two that are to have so much {@code room}, {@code least} of which is wanting at least. */
    Between(final Place one, final Place other, final double room, final double least) {
        this(one, other, one.left(other), least, room);
    }

    private Between(final Place one, final Place other, final boolean left, final double least, final double room) {
        this(one, other, left, Math.max(least, left ? room - Math.min(one.edges(other)[0], one.edges(other)[1])
                + one.right() : room + Math.max(one.edges(other)[0], one.edges(other)[1]) + one.left()));
    }

    /** Which way the one is to go: above nothing, to its left. */
    int way() {
        return left ? 1 : -1;
    }

    /** Which way the other is to go, to its own left or right. */
    int otherWay() {
        return left == one.against(other) ? 1 : -1;
    }
}
