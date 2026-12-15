package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonStandard;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/**
 * The expressways: each carriageway and slip road, where one leaves another or joins it, and where one passes over
 * another. Built, until Singapore's own standard is written down, to the common one.
 *
 * @param roads       its roads
 * @param forks       where one leaves another or joins it
 * @param separations where one passes over another
 */
public record Expressways(List<Mapped> roads, List<Fork> forks, List<Separation> separations)
        implements Scalar {

    /** Singapore's, keeping left, within nobody's in particular. */
    public static final Authority SINGAPORE = new Authority("Singapore", Optional.of(CommonStandard.ANYONE),
            Side.LEFT);
    /** The year the map they were made from is of. */
    private static final Year YEAR = Year.of(2026);

    public Expressways {
        roads = List.copyOf(roads);
        forks = List.copyOf(forks);
        separations = List.copyOf(separations);
    }

    /** Them as the text kept with this module has them. */
    public Expressways() {
        this(new RoadText().kept());
    }

    private Expressways(final Expressways other) {
        this(other.roads, other.forks, other.separations);
    }

    /** Them as a network of roads. */
    public Network network() {
        return new Network(new Governed(SINGAPORE, YEAR), roads.stream().map(Mapped::road).toList(), List.of(), forks,
                separations, List.of());
    }
}
