package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** The peaks of a place that somebody has named. */
public record NamedPeaks(List<NamedPeak> all) implements Scalar {

    public NamedPeaks {
        all = List.copyOf(all);
    }

    /** None that is known. */
    public NamedPeaks() {
        this(List.of());
    }
}
