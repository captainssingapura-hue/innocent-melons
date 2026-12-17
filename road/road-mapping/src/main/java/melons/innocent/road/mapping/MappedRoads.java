package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.tracing.Trace;

import java.util.List;
import java.util.Objects;

/**
 * Roads made from a map: each with the real one's line, where one leaves another or joins it, and where one passes over
 * another.
 *
 * @param governed    whose they are
 * @param roads       them
 * @param forks       where one leaves another or joins it
 * @param separations where one passes over another
 */
public record MappedRoads(Governed governed, List<Mapped> roads, List<Fork> forks, List<Separation> separations)
        implements Scalar {

    public MappedRoads {
        Objects.requireNonNull(governed, "governed");
        roads = List.copyOf(roads);
        forks = List.copyOf(forks);
        separations = List.copyOf(separations);
    }

    /** Them as a network of roads. */
    public Network network() {
        return new Network(governed, roads.stream().map(Mapped::road).toList(), List.of(), forks, separations,
                List.of());
    }

    /** Them in a mirror standing along the map, the real ones with them: whoever they are of keeps the other side. */
    public MappedRoads mirrored() {
        final Network mirrored = new Mirrored(network()).network();
        return new MappedRoads(mirrored.governed(), roads.stream().map(mapped -> new Mapped(mirrored.road(mapped.road()
                .name()).orElseThrow(), new Trace(mapped.real().places().stream().map(place -> new Trace.Place(
                        -place.x(), place.z())).toList()))).toList(), mirrored.forks(), mirrored.separations());
    }
}
