package melons.innocent.road.standard.defaults;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.Standard;

/**
 * What one standard says, of one kind of thing, for each of its classes of road. The classes are a closed sum, so one
 * forgotten does not compile; a class it has nothing to say for is said so.
 *
 * @param <A> the classes the standard knows
 * @param <T> what is said
 */
public interface TypeDefaults<A extends Requirement, T> extends StatelessFunctionalObject {

    /** The standard. */
    Standard<A> standard();

    /** What it says for a road of class {@code asked}. */
    ByCarrier<T> of(A asked);
}
