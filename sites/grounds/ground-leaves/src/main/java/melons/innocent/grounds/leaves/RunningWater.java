package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Location;

import java.util.List;

/**
 * A water that runs along a line.
 *
 * @param runs what it runs as
 * @param name what it is called; nothing, where that is not known
 * @param line its line from end to end
 */
public record RunningWater(Runs runs, String name, List<Location> line) implements Scalar {

    /** What a water runs as: a river, a stream, or whatever is dug for it and is smaller, a ditch or a drain. */
    public enum Runs {
        RIVER, STREAM, DITCH
    }

    public RunningWater {
        line = List.copyOf(line);
        if (runs == null || name == null) {
            throw new IllegalArgumentException("a water runs as something, and is called something or nothing");
        }
    }
}
