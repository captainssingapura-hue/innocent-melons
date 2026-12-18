package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** The layers a pitch is laid in, the topmost first. */
public record Layers(List<Layer> all) implements Scalar {

    public Layers {
        all = List.copyOf(all);
        if (all.isEmpty()) {
            throw new IllegalArgumentException("a pitch is laid in one layer at least");
        }
    }

    /** How deep they are together. */
    public double deep() {
        return all.stream().mapToDouble(Layer::thick).sum();
    }
}
