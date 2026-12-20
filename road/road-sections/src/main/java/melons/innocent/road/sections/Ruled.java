package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;

import java.util.List;

/**
 * A line along a section where something may be painted: an edge of a carriageway's lanes, or where one lane is beside
 * the next. What is painted there, if anything is, is for whoever dresses it to say.
 *
 * @param line it, the way the traffic goes
 * @param kind which of those it is
 */
public record Ruled(List<Pose> line, Kind kind) implements Scalar {

    /** The line its lanes are to the right of, or to the left of; or between two that go the same way. */
    public enum Kind { LEFT, RIGHT, BETWEEN }

    public Ruled {
        line = List.copyOf(line);
    }
}
