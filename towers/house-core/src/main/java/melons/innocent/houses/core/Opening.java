package melons.innocent.houses.core;

import melons.innocent.towers.core.Seat;
import melons.innocent.towers.core.Side;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Where;

import java.util.List;

/**
 * The opening in a house's frame that a wall fills: the clear room between two posts, from the floor to the underside
 * of the beam over it. What fills it is said in the opening's own frame: across from the first post's face, up from the
 * floor, and out of the house from the posts' middles.
 */
record Opening(Skeleton skeleton, Framed framed, Where where) {

    private List<Double> lines() {
        return where.side().across() ? skeleton.across() : skeleton.along();
    }

    private double post(final int line) {
        final Posts posts = new Posts(skeleton, framed);
        return where.side().across() ? posts.across(lines().get(line)) : posts.along(lines().get(line));
    }

    private double from() {
        return post(where.bay()) + framed.post() / 2;
    }

    double wide() {
        return post(where.bay() + 1) - framed.post() / 2 - from();
    }

    double high() {
        final boolean last = where.storey() + 1 == skeleton.storeys();
        return skeleton.levels().get(where.storey() + 1) - skeleton.levels().get(where.storey()) - framed.high()
                - (last ? 0 : Carpentry.FLOOR);
    }

    /** Where it lies in the house. */
    Seat seat() {
        return new Seat(where.side(), from(), skeleton.levels().get(where.storey()), face());
    }

    /** How far the middles of the posts of its side are from the middle of the house. */
    private double face() {
        return (where.side().across() ? skeleton.deep() : skeleton.wide()) - framed.post() / 2;
    }

    /** Where the gable over its side lies: its middle under the ridge, its foot on the tie beam. */
    Seat gable() {
        return new Seat(where.side(), 0, skeleton.levels().getLast(), face());
    }

    /** Whether the way in is here: in the front of the ground storey, in its middle bay or the one after it. */
    boolean door() {
        return where.side() == Side.FRONT && where.storey() == 0 && where.bay() == (skeleton.across().size() - 1) / 2;
    }

    /** Whether there is a window: in every bay of the front and the back but the way in's. */
    boolean window() {
        return where.side().across() && !door();
    }
}
