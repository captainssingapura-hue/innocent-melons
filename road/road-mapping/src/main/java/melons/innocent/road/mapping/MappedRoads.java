package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.SectionValues;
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
 * @param junctions   where they meet on the level
 * @param names       what streets are called along them, where the map says
 */
public record MappedRoads(Governed governed, List<Mapped> roads, List<Fork> forks, List<Separation> separations,
                          List<Junction> junctions, SectionValues<String> names)
        implements Scalar {

    public MappedRoads {
        Objects.requireNonNull(governed, "governed");
        roads = List.copyOf(roads);
        forks = List.copyOf(forks);
        separations = List.copyOf(separations);
        junctions = List.copyOf(junctions);
        Objects.requireNonNull(names, "names");
    }

    /** Roads that meet nowhere on the level, or where that is not said. */
    public MappedRoads(final Governed governed, final List<Mapped> roads, final List<Fork> forks,
                       final List<Separation> separations) {
        this(governed, roads, forks, separations, List.of(), new SectionValues<>());
    }

    /** Them as a network of roads. */
    public Network network() {
        return new Network(governed, roads.stream().map(Mapped::road).toList(), junctions, forks, separations,
                List.of());
    }

    /** Them in a mirror standing along the map, the real ones with them: whoever they are of keeps the other side. */
    public MappedRoads mirrored() {
        final Network mirrored = new Mirrored(network()).network();
        return new MappedRoads(mirrored.governed(), roads.stream().map(mapped -> new Mapped(mirrored.road(mapped.road()
                .name()).orElseThrow(), new Trace(mapped.real().places().stream().map(place -> new Trace.Place(
                        -place.x(), place.z())).toList()))).toList(), mirrored.forks(), mirrored.separations(),
                mirrored.junctions(), names);
    }
}
