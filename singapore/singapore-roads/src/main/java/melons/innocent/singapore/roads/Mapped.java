package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.tracing.Trace;

import java.util.Objects;

/**
 * A road of the map: as it is asked to be, where its line starts, and the real road's line it was made from.
 *
 * @param road  it, as it is asked to be
 * @param start where its line starts and which way it heads
 * @param real  places along the real road's line, moved from its middle to its right edge, where this one's line is
 */
public record Mapped(Road road, Pose start, Trace real) implements Scalar {

    public Mapped {
        Objects.requireNonNull(road, "road");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(real, "real");
    }
}
