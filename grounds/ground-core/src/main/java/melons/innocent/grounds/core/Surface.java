package melons.innocent.grounds.core;

import com.example.fxsuite.math.graph.Graph;
import hue.captains.singapura.tao.ontology.Scalar;

/**
 * The top of a piece of ground as a shape of its own: the graph of its named points and the lines between them, the
 * surface being filled in between. Of a pitch, four points and the flat they bound.
 */
public record Surface(Graph<Corner, Straight> graph) implements Scalar {

    /** How high it is over the spot so far across and along: so far that of its points, being flat between them. */
    public double high(final double across, final double along) {
        return graph.vertices().listed().stream().mapToDouble(corner -> corner.at().up()).average().orElseThrow();
    }
}
