package melons.innocent.core.faces;

import com.example.fxsuite.taxonomy.Node;
import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a piece of a face is of.
 *
 * @param material the material, a leaf of the tree of them
 * @param red      its colour, for a material that leaves its colour to the thing: so much red, of one
 * @param green    so much green
 * @param blue     so much blue
 * @param clear    whether it is seen through
 */
public record Cover(Node material, double red, double green, double blue, boolean clear) implements Scalar {

    /** {@code material} in its own colour, not seen through. */
    public Cover(final Node material) {
        this(material, 1, 1, 1, false);
    }
}
