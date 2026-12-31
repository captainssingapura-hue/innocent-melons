package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Location;

import java.util.List;

/**
 * A lake whose shore is known: how high it stands is the land's to say.
 *
 * @param name    what it is called
 * @param shore   its shore, going round once
 * @param deepest how deep it is at its deepest, in metres
 */
public record StandingWater(String name, List<Location> shore, double deepest) implements Scalar {

    public StandingWater {
        shore = List.copyOf(shore);
        if (name == null || shore.size() < 3 || !(deepest > 0 && Double.isFinite(deepest))) {
            throw new IllegalArgumentException("no lake has " + shore.size() + " corners and is " + deepest
                    + " m deep");
        }
    }
}
