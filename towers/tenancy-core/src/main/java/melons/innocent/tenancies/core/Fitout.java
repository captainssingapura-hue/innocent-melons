package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/** What a tenancy puts in its rooms besides its floors, stair and front: nothing, or what an eating place has. */
public sealed interface Fitout extends Scalar {

    /** Nothing: the room as it is let, with its floors, stair and front. */
    record Bare() implements Fitout {
    }

    /**
     * A counter and a kitchen's partition on the lowest floor, and tables with a bench each side upstairs; each box
     * and spot in the tenancy's own frame, a table's spot being the middle of its foot on its floor.
     *
     * @param counter the counter
     * @param kitchen the partition that shuts the kitchen off
     * @param tables  where each table stands
     */
    record Eatery(Bounds counter, Bounds kitchen, List<Spot> tables) implements Fitout {

        public Eatery {
            tables = List.copyOf(tables);
        }
    }
}
