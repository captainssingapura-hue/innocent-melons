package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * Where the ground is known more finely than all over, one oblong after another: within each of them its heights are
 * the ground's, and where two lie over each other the later one's are.
 */
public record FinerHeights(List<HeightGrid> grids) implements Scalar {

    public FinerHeights {
        grids = List.copyOf(grids);
    }

    /** Nowhere. */
    public FinerHeights() {
        this(List.of());
    }
}
