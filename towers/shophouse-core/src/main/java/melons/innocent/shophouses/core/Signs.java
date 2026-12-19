package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/** What a board over a shop says: a building has none of its own; a tenancy puts one up over its front. */
public interface Signs {

    /**
     * One shop's board: the name written on it, in the letters there are (Latin capitals, figures and a few signs),
     * and the colour it is painted, so much red, green and blue, of one. Its letters glow, pale on a dark board and
     * dark on a pale one.
     */
    record Board(String name, double red, double green, double blue) implements Scalar {
    }
}
