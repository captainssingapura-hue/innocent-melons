package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * The sub-units a row of shop houses offers to be let, one to each bay and storey: each the room within the walls
 * about it, from its floor's top to the underside of the floor over it and from its front to its back wall, in the
 * row's own frame as the row stands; and whether the row fronts toward the most along, so its units' fronts do.
 */
public record Units(List<Unit> all, boolean mirrored) implements Scalar {

    public Units {
        all = List.copyOf(all);
    }

    /** One unit: its bay, counted from the street's left, its storey, the ground's nothing, and its room. */
    public record Unit(int bay, int storey, Bounds room) implements Scalar {
    }

    /** How many bays the row has. */
    public int bays() {
        return (int) all.stream().filter(unit -> unit.storey() == 0).count();
    }

    /** How many storeys it has. */
    public int storeys() {
        return all.isEmpty() ? 0 : all.size() / bays();
    }
}
