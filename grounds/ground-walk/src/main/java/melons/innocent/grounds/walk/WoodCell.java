package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/**
 * A square of a land, 250 m each way, as its trees are taken together: known by the land and by which it is across and
 * along, counted from the land's middle, and nothing more. What stands in it is worked out from that when it is asked,
 * for that ground alone, and is the same every time.
 */
record WoodCell(Relief land, int column, int row) {

    /** How far each is across, and along, in centimetres. */
    static final double SIZE = 25_000;

    /** Its least corner. */
    double across() {
        return column * SIZE;
    }

    double along() {
        return row * SIZE;
    }

    double middle() {
        return across() + SIZE / 2;
    }

    double beyond() {
        return along() + SIZE / 2;
    }

    /** The trees whose feet are in it, or within {@code reach} of it, across or along. */
    List<Grown> trees(final double reach) {
        return land.heights().map(heights -> heights.grown(middle(), beyond(), SIZE / 2 + reach, land::high)).orElse(
                List.of()).stream().filter(one -> one.sort().tree()).toList();
    }
}
