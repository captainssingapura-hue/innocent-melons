package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * Which of a row's units have no floor of the row's over them, since what is let there is of several storeys and
 * lays a floor of its own between them: each a bay, counted from the street's left, and a storey, the ground's
 * nothing. The slab over a unit is left out only within the walls about it, the strip of it over each wall's line
 * kept as a beam. None, unless said; the roof is never left out.
 */
public record Open(List<Cell> cells) implements Scalar {

    public Open {
        cells = List.copyOf(cells);
    }

    /** No floor of the row's over the unit of this bay and storey. */
    public record Cell(int bay, int storey) implements Scalar {
    }
}
