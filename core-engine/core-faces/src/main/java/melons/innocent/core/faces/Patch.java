package melons.innocent.core.faces;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * One four-cornered piece of a sheet: its corners in order round it, and which way the surface faces at each, so that
 * pieces that share a corner are lit as one surface there.
 */
public record Patch(List<Spot> corners, List<Spot> facings) implements Scalar {

    public Patch {
        corners = List.copyOf(corners);
        facings = List.copyOf(facings);
        if (corners.size() != 4 || facings.size() != 4) {
            throw new IllegalArgumentException("a patch has four corners, and a facing at each");
        }
    }
}
