package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** Everything that is attached to a pitch. */
public record Fixtures(List<Fixed> all) implements Scalar {

    public Fixtures {
        all = List.copyOf(all);
    }
}
