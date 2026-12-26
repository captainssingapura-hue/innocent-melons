package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Requirement;

import java.time.Year;
import java.util.List;

/**
 * An edition of a standard roads are built to: a function from the classes of road it knows, a sum closed under
 * {@link Requirement}, to the rules a road of each keeps. The same rules for the same class every time, and nothing
 * else read: no land, and no day's date.
 *
 * @param <A> the classes it knows
 */
public interface Standard<A extends Requirement> extends StatelessFunctionalObject {

    /** What it is called. */
    String name();

    /** Whose it is. */
    Authority authority();

    /** The year it is in force from, until another edition of the same authority's knowing the same classes is. */
    Year from();

    /** The classes it knows. */
    Class<A> knows();

    /** Every class it knows, each once. */
    List<A> every();

    /** The rules a road of class {@code asked} keeps. */
    Rules rules(A asked);
}
