package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;

import java.util.List;
import java.util.Optional;

/**
 * What would grow on a land were nothing built on it: at each spot by what covers the land there, how high it is and
 * how steep, as its heights say. Whoever has the ground there has it grow, or does not.
 *
 * @param land the land as nature left it, whatever is dug in it since
 */
public record Wild(Relief land) implements Scalar {

    private Optional<Woods> woods() {
        return land.heights().flatMap(Heights::woods);
    }

    /** How high over the ground the tops of the trees about a spot would be. */
    double over(final double across, final double along) {
        return woods().map(woods -> woods.over(across, along)).orElse(0.0);
    }

    /** The trees that would stand within {@code reach} of a spot. */
    List<Grown> standing(final double across, final double along, final double reach) {
        return woods().map(woods -> woods.standing(across, along, reach, land::natural)).orElseGet(() -> told(across,
                along, reach, true));
    }

    /** What would grow low there. */
    List<Grown> low(final double across, final double along, final double reach) {
        return woods().map(woods -> woods.low(across, along, reach, land::natural)).orElseGet(() -> told(across, along,
                reach, false));
    }

    /** Of what a land knows to grow that knows nothing of its woods, the trees or the rest. */
    private List<Grown> told(final double across, final double along, final double reach, final boolean trees) {
        return land.heights().map(heights -> heights.grown(across, along, reach, land::natural)).orElse(List.of())
                .stream().filter(one -> one.sort().tree() == trees).toList();
    }
}
