package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.attributes.Id;

import java.util.List;

/** What an earthwork supports, each by its identity, one after another the way it goes. */
public record Supported(List<Id> all) implements Scalar {

    public Supported {
        all = List.copyOf(all);
    }
}
