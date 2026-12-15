package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * What a strip is built of, down from its top: its layers, one on another. What carries a road carries it at the foot
 * of them.
 *
 * @param layers them, the topmost first
 */
public record Pavement(List<Layer> layers) implements Scalar {

    /**
     * A layer.
     *
     * @param of    what it is of: asphalt, crushed stone
     * @param thick how thick, in centimetres
     */
    public record Layer(String of, double thick) implements Scalar {

        public Layer {
            Measure.INSTANCE.named(of, "what a layer is of");
            Measure.INSTANCE.above(thick, "a layer's thickness");
        }
    }

    public Pavement {
        layers = List.copyOf(layers);
        if (layers.isEmpty()) {
            throw new IllegalArgumentException("a pavement of one layer at least");
        }
    }

    /** How deep it is, all told, in centimetres. */
    public double depth() {
        double depth = 0;
        for (final Layer layer : layers) {
            depth += layer.thick();
        }
        return depth;
    }
}
