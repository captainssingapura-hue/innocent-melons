package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Plain;
import melons.innocent.grounds.core.Growing;

/**
 * What is solid of a tree that stands in for one: a box round its trunk, from under its foot to its crown's middle.
 *
 * @param sort  the sort of tree
 * @param sized how many times as big as is usual
 */
record Stem(Growing sort, double sized) {

    /** How far under its foot it goes, so none hangs over falling ground. */
    static final double UNDER = 150;

    /** It, in the tree's own frame. */
    Plain solid() {
        final double out = (sort == Growing.CONIFER ? 22 : 28) * sized;
        final double high = (sort == Growing.CONIFER ? 1_000 : 800) * sized;
        return new Plain(new Bounds(new Spot(-out, -UNDER, -out), new Spot(out, high, out)));
    }
}
