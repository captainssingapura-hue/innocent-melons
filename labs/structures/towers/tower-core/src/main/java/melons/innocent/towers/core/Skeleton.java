package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * What every aspect of a tower is worked out from, and nothing else of it: the lines its columns stand on, how high
 * each floor is, and where its core is. In its own frame, its middle over nothing and its ground at nothing.
 *
 * @param across where its lines are across, the least first
 * @param along  where they are along
 * @param levels how high each floor is, the ground's first and the roof's last
 * @param core   the room its core takes on the ground
 */
public record Skeleton(List<Double> across, List<Double> along, List<Double> levels, Bounds core) implements Scalar {

    /** How thick a floor is, a column and a wall of the core. */
    static final double SLAB = 30;
    static final double COLUMN = 80;
    static final double WALL = 30;

    public Skeleton {
        across = List.copyOf(across);
        along = List.copyOf(along);
        levels = List.copyOf(levels);
    }

    /** How many storeys it has. */
    public int storeys() {
        return levels.size() - 1;
    }

    /** How far it reaches each way across. */
    public double wide() {
        return across.getLast();
    }

    /** How far it reaches each way along. */
    public double deep() {
        return along.getLast();
    }
}
