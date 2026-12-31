package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * The lakes of a place that have beds: those whose shores are known, and those that are said by their sizes alone.
 */
public record StandingWaters(List<StandingWater> lakes, List<Tarn> tarns) implements Scalar {

    public StandingWaters {
        lakes = List.copyOf(lakes);
        tarns = List.copyOf(tarns);
    }

    /** None. */
    public StandingWaters() {
        this(List.of(), List.of());
    }
}
