package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;

import java.util.Objects;

/**
 * A road, as a concept on a network: a name, and what is asked of whatever is built of it. It has no shape, no place
 * and no height, and keeps no list of its sections; they say that they are of it.
 *
 * @param name    what it is called
 * @param asked   what class of road it is
 * @param dressed what it has besides its pavement, if that is not as its class has it
 */
public record Road(String name, Requirement asked, Given<Dressing> dressed) implements Scalar {

    public Road {
        Objects.requireNonNull(dressed, "dressed");
    }

    /** Dressed as its class is. */
    public Road(final String name, final Requirement asked) {
        this(name, asked, new Given.Derived<>());
    }
}
