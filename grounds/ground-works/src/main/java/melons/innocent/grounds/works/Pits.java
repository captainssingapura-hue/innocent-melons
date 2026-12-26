package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Pad;

import java.util.List;

/**
 * What a groundwork digs out of the land under its building's foot, besides levelling it: a pit for each room the
 * building wants empty there. None, for most buildings.
 *
 * @param all the pits, each as it lies in the land
 */
public record Pits(List<Pad> all) implements Scalar {

    public Pits {
        all = List.copyOf(all);
    }
}
