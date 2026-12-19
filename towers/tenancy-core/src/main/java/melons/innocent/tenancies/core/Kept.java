package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * What of the building passes through a tenancy's room or bounds it, and may not be touched: shear walls, columns,
 * the slabs under and over it. Boxes in the tenancy's own frame, handed to it when it is let; it knows nothing else
 * of the building.
 */
public record Kept(List<Bounds> all) implements Scalar {

    public Kept {
        all = List.copyOf(all);
    }
}
