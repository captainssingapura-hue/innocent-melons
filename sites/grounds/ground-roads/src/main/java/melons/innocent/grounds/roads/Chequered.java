package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.dressing.Chequers;

import java.util.ArrayList;
import java.util.List;

/**
 * The white squares of a line of chequers across a part of a road, as much of it as is on that part.
 *
 * @param top    the pavement's top, from edge to edge
 * @param said   the chequers
 * @param begins how far along the section the part begins, in centimetres
 * @param ends   and where it ends
 */
record Chequered(Strip top, Chequers said, double begins, double ends) {

    /** What is shorter than this is not painted, in centimetres. */
    private static final double LEAST = 1;

    List<Flat> squares() {
        final double wide = top.right().getFirst().minus(top.left().getFirst()).length();
        final int many = (int) Math.max(1, Math.round(wide / said.square()));
        final double length = top.along().getLast();
        final List<Flat> squares = new ArrayList<>();
        for (int row = 0; row < said.rows(); row++) {
            final double from = Math.max(0, along(said.at() + row * said.square(), length));
            final double to = Math.min(length, along(said.at() + (row + 1) * said.square(), length));
            if (to > from + LEAST) {
                // square across the road first, for in a bend its inner edge is shorter than its outer one
                final Strip across = top.part(from, to);
                for (int one = row % 2; one < many; one += 2) {
                    squares.addAll(new Strip(line(across, (double) one / many), line(across, (one + 1.0) / many))
                            .flats());
                }
            }
        }
        return squares;
    }

    /** How far along a line that is so long, from where the part begins to where it ends, a place of the section is. */
    double along(final double place, final double length) {
        return (place - begins) * length / (ends - begins);
    }

    /** What is such a share of the breadth of {@code strip} from its left edge, all along it. */
    private List<Spot> line(final Strip strip, final double share) {
        final List<Spot> line = new ArrayList<>();
        for (int k = 0; k < strip.left().size(); k++) {
            final Spot left = strip.left().get(k);
            line.add(left.plus(strip.right().get(k).minus(left).times(share)));
        }
        return line;
    }
}
