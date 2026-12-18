package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/** Everything that is attached to a tower, of whatever kinds. */
public record Attachments(List<Attached> all) implements Scalar {

    public Attachments {
        all = List.copyOf(all);
    }
}
