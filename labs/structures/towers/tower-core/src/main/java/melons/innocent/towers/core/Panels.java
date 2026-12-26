package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** Where a tower has panels: every bay of every storey of every side. */
public record Panels(List<Where> all) implements Scalar {

    public Panels {
        all = List.copyOf(all);
    }
}
