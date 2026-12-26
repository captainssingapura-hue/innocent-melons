package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;

import java.util.List;
import java.util.Objects;

/**
 * Roads kept as text, a line to each thing, its parts apart by tabs: those made from a map, with the real ones' lines;
 * and a network of them that has been raised.
 *
 * @param called   what they are, for whoever reads the text
 * @param governed whose they are, which the text does not say
 */
public record RoadLines(String called, Governed governed) implements Scalar {

    public RoadLines {
        Objects.requireNonNull(called, "called");
        Objects.requireNonNull(governed, "governed");
    }

    /** {@code roads} as lines. */
    public List<String> written(final MappedRoads roads) {
        return new Writing(called, false).written(roads);
    }

    /** What such lines say. */
    public MappedRoads read(final List<String> lines) {
        return new Reading(governed).read(lines);
    }

    /** A network of them that has been raised, as lines. */
    public List<String> written(final Network raised) {
        return new Writing(called, true).written(raised);
    }

    /** What such lines say. */
    public Network raised(final List<String> lines) {
        return new Reading(governed).raised(lines);
    }
}
