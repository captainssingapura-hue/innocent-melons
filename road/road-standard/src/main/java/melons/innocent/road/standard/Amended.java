package melons.innocent.road.standard;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Requirement;

import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * A standard made over by an authority, within another's, which says only what it changes: a province's, the rest of
 * which is its country's.
 *
 * @param name      what it is called
 * @param authority whose it is
 * @param from      the year it is in force from
 * @param of        the edition it makes over
 * @param change    the rules it makes of that edition's, for a class of road
 * @param <A>       the classes it knows
 */
public record Amended<A extends Requirement>(String name, Authority authority, Year from, Standard<A> of,
                                             BiFunction<A, Rules, Rules> change) implements Standard<A> {

    public Amended {
        Objects.requireNonNull(authority, "authority");
        Objects.requireNonNull(change, "change");
        if (from.isBefore(of.from())) {
            throw new IllegalArgumentException(name + " makes over " + of.name() + " before it is in force");
        }
    }

    @Override
    public Class<A> knows() {
        return of.knows();
    }

    @Override
    public List<A> every() {
        return of.every();
    }

    @Override
    public Rules rules(final A asked) {
        return change.apply(asked, of.rules(asked));
    }
}
