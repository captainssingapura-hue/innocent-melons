package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Pavement;
import melons.innocent.road.spec.Strip;

import java.util.Objects;

/**
 * What a class of road's strips are built of. The same wherever it is laid: what lies under it is made fit to carry it,
 * and it is not made thicker for weak ground.
 *
 * @param driven what its lanes and shoulders are built of, and what stands on them
 * @param walked what its footways are
 */
public record Built(Pavement driven, Pavement walked) implements Scalar {

    public Built {
        Objects.requireNonNull(driven, "driven");
        Objects.requireNonNull(walked, "walked");
    }

    /** What {@code strip} is built of. */
    public Pavement of(final Strip strip) {
        return strip instanceof Strip.Footway ? walked : driven;
    }
}
