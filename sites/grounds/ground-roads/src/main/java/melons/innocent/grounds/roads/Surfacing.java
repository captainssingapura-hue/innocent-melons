package melons.innocent.grounds.roads;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import java.util.Objects;
import melons.innocent.towers.core.Glue;

/**
 * What a road is surfaced with, as it is driven on and as it is seen: asphalt on concrete, unless its class is said to
 * be of something else.
 *
 * @param top   what its top is of
 * @param sides what is seen of it along its edges, down to its groundwork
 * @param thick how thick it is, in centimetres: by as much more than what is built is set into its groundwork, it
 *              stands out of that
 */
public record Surfacing(Node top, Node sides, double thick) implements Scalar {

    public Surfacing {
        Objects.requireNonNull(top, "top");
        Objects.requireNonNull(sides, "sides");
        if (!(thick > new Glue().thick())) {
            throw new IllegalArgumentException("a surfacing stands out of its groundwork: " + thick);
        }
    }

    /** Asphalt. */
    public Surfacing() {
        this(new Materials.Asphalt(), new Materials.Concrete(), new Pavement().thick());
    }
}
