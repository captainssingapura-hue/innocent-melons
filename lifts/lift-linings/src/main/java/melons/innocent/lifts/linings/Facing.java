package melons.innocent.lifts.linings;

import melons.innocent.core.index.Bounds;
import melons.innocent.lifts.spec.Finish;

import java.util.List;

/**
 * One piece of what a lift is drawn as: a box of one finish.
 *
 * @param with the part of the lift it goes with, the way down to it, the outermost first; none, for what never moves
 * @param of   what it is of
 * @param box  where it is, in that part's own frame
 */
public record Facing(List<String> with, Finish of, Bounds box) {

    public Facing {
        with = List.copyOf(with);
    }
}
