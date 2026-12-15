package melons.innocent.road.rising;

import java.util.ArrayList;
import java.util.List;

/**
 * What is wished of the heights of all the places: each wish that some of them, each so many times over, come to so
 * much, or to so much at least, and how dearly. Heights in metres. Filled once, and then only read.
 */
final class Wishes {

    /**
     * A wish.
     *
     * @param places which places
     * @param times  how many times over each is taken
     * @param amount what they are to come to
     * @param care   how dearly it is wished: what missing it by one costs
     * @param least  whether more will do too
     */
    record Wish(int[] places, double[] times, double amount, double care, boolean least) {

        /** How far {@code heights} are from it: short of it, below nothing. */
        double missed(final double[] heights) {
            double sum = -amount;
            for (int k = 0; k < places.length; k++) {
                sum += times[k] * heights[places[k]];
            }
            return sum;
        }
    }

    private final int count;
    private final List<Wish> all = new ArrayList<>();

    /** Of {@code count} places, nothing wished yet. */
    Wishes(final int count) {
        this.count = count;
    }

    /** How many places there are. */
    int count() {
        return count;
    }

    List<Wish> all() {
        return all;
    }

    void add(final Wish wish) {
        all.add(wish);
    }
}
