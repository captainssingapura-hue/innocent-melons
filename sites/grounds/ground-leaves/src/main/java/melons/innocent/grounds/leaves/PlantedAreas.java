package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** What of a place is planted. */
public record PlantedAreas(List<PlantedArea> all) implements Scalar {

    public PlantedAreas {
        all = List.copyOf(all);
    }

    /** Nothing. */
    public PlantedAreas() {
        this(List.of());
    }
}
