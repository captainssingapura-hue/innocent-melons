package melons.innocent.core.touch;

import com.example.fxsuite.taxonomy.Node;

/**
 * One line of a table of touches: what comes of any that is of one node touching any that is of another, in any state
 * that is of a third.
 *
 * @param touches what touches, or a branch of such
 * @param touched what it touches, or a branch of such
 * @param state   the state that is in, or a branch of such
 * @param hold    what comes of it
 * @param from    who set it and from what, so that no figure set by eye is taken for one that was measured
 */
public record Line(Node touches, Node touched, Node state, Hold hold, String from) {

    public Line {
        if (from.isBlank()) {
            throw new IllegalArgumentException("a line says where its figures are from: " + touches.name() + " on "
                    + touched.name() + ", " + state.name());
        }
    }
}
