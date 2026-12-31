package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Location;

import java.util.List;

/**
 * Ground whose trees somebody planted.
 *
 * @param with  what it is planted with
 * @param round its outline, going round once
 */
public record PlantedArea(Planting with, List<Location> round) implements Scalar {

    /** What it may be planted with. */
    public enum Planting {
        OIL_PALMS
    }

    public PlantedArea {
        round = List.copyOf(round);
        if (with == null) {
            throw new IllegalArgumentException("what is planted is planted with something");
        }
    }
}
