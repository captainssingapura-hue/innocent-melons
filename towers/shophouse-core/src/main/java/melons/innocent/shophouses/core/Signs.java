package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * Whether each shop has a board over its front for its name: a painted board, each shop its own colour; boards
 * with the shops' names written on them; or none.
 */
public sealed interface Signs extends Scalar {

    /** A plain painted board over each shop, each along the row in the next of a few colours, with nothing on it. */
    record Boards() implements Signs {
    }

    /**
     * A board over each shop with its name on it, the shops named in the order they stand as the street sees them,
     * from its left to its right; a shop past the last name has a plain board, and a name past the last shop is not
     * written anywhere.
     */
    record Named(List<Board> boards) implements Signs {

        public Named {
            boards = List.copyOf(boards);
        }
    }

    /** No boards. */
    record None() implements Signs {
    }

    /**
     * One shop's board: the name written on it, in the letters there are (Latin capitals, figures and a few signs),
     * and the colour it is painted, so much red, green and blue, of one. Its letters glow, pale on a dark board and
     * dark on a pale one.
     */
    record Board(String name, double red, double green, double blue) implements Scalar {
    }
}
