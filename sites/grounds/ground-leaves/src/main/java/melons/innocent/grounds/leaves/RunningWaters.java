package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** The rivers and streams of a place. */
public record RunningWaters(List<RunningWater> all) implements Scalar {

    public RunningWaters {
        all = List.copyOf(all);
    }

    /** None. */
    public RunningWaters() {
        this(List.of());
    }
}
