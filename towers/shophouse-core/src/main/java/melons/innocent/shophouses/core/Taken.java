package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * Which of a row's units a tenant fits out: each a bay, counted from the street's left, and a storey, the ground's
 * nothing. The row leaves its own front of each of them out, for the tenant's own. Every other unit keeps the row's
 * front, whether nothing is let in it or what is let there does nothing to it. None, unless said.
 *
 * @param cells the units
 */
public record Taken(List<Open.Cell> cells) implements Scalar {

    public Taken {
        cells = List.copyOf(cells);
    }

    /** Whether the unit of bay {@code bay} and storey {@code storey} is among them. */
    public boolean takes(final int bay, final int storey) {
        return cells.contains(new Open.Cell(bay, storey));
    }
}
