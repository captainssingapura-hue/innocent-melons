package melons.innocent.frame.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The outline of a closed section with round corners, about its middle: seen along the crossmember it is of, {@code u}
 * ahead and {@code v} up. Round from its front, over its top, down its back and along its bottom; its top and bottom in
 * several pieces each, so an end can be cut to a curved side.
 *
 * @param wide  how wide it is
 * @param high  how high it is
 * @param round how round its corners are
 */
public record Ring(double wide, double high, double round) {

    /** How many flats a corner is drawn in, and how many pieces its top is, and its bottom. */
    private static final int CORNER = 6;
    private static final int PIECES = 6;
    /** Its top: the first of its spots and the last; and its bottom. */
    static final int TOP = CORNER;
    static final int TOP_END = CORNER + PIECES;
    static final int BOTTOM = TOP_END + 2 * CORNER + 1;
    static final int BOTTOM_END = BOTTOM + PIECES;

    /** A spot of it, and the way out from it there. */
    record On(double u, double v, double outU, double outV) {
    }

    /** Its spots, round. */
    List<On> spots() {
        final double u = wide / 2 - round;
        final double v = high / 2 - round;
        final List<On> all = new ArrayList<>();
        corner(all, u, v, 0);
        flat(all, u, v + round, -u, 1);
        corner(all, -u, v, 1);
        corner(all, -u, -v, 2);
        flat(all, -u, -v - round, u, -1);
        corner(all, u, -v, 3);
        return all;
    }

    /** A corner about a middle, from {@code quarter} quarters round on to the next. */
    private void corner(final List<On> all, final double u, final double v, final int quarter) {
        for (int k = 0; k <= CORNER; k++) {
            final double turn = Math.PI / 2 * (quarter + (double) k / CORNER);
            final double c = Math.cos(turn);
            final double s = Math.sin(turn);
            all.add(new On(u + round * c, v + round * s, c, s));
        }
    }

    /** What is between two corners of its top or its bottom. */
    private void flat(final List<On> all, final double from, final double v, final double to, final int up) {
        for (int k = 1; k < PIECES; k++) {
            all.add(new On(from + (to - from) * k / PIECES, v, 0, up));
        }
    }
}
