package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * The units a building offers to be let: the building by storeys, each storey by divisions, a unit to each division of
 * each storey. Each is a room, in the building's own frame, fronting the most along as the building does; a row of shop
 * houses divides each storey into its bays, and another kind may divide its storeys as it says.
 *
 * @param all every unit
 */
public record Units(List<Unit> all) implements Scalar {

    public Units {
        all = List.copyOf(all);
    }

    /** One unit: its division of its storey, counted from the street's left, its storey, the ground's nothing. */
    public record Unit(int division, int storey, Bounds room) implements Scalar {
    }

    /** How many divisions its ground storey has. */
    public int divisions() {
        return (int) all.stream().filter(unit -> unit.storey() == 0).count();
    }

    /** How many storeys it has. */
    public int storeys() {
        return all.stream().mapToInt(Unit::storey).max().orElse(-1) + 1;
    }
}
