package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;

/** What a tenancy puts in its rooms besides its floors, stair and front: nothing, an eating place's, or rooms. */
public sealed interface Fitout extends Scalar {

    /** Nothing: the room as it is let, with its floors, stair and front. */
    record Bare() implements Fitout {
    }

    /**
     * A counter and the partition that shuts its kitchen off, in pieces round whatever passes through it, and tables
     * with a bench each side; each box and spot in the tenancy's own frame, a table's spot being the middle of its
     * foot on its floor.
     *
     * @param counter the counter
     * @param kitchen the pieces of the partition that shuts the kitchen off
     * @param tables  where each table stands
     */
    record Eatery(Bounds counter, List<Bounds> kitchen, List<Spot> tables) implements Fitout {

        public Eatery {
            kitchen = List.copyOf(kitchen);
            tables = List.copyOf(tables);
        }
    }

    /** Light partitions that bear nothing, dividing it into rooms: each a box in the tenancy's own frame. */
    record Partitioned(List<Bounds> walls) implements Fitout {

        public Partitioned {
            walls = List.copyOf(walls);
        }
    }
}
