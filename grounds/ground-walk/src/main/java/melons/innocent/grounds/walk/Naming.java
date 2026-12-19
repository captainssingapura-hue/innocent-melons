package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Summits;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * What a summit found on a land is called: looked up wherever names are kept, which may take a while and is asked
 * on a thread of its own. Nothing, where nothing that is kept fits it.
 */
public interface Naming {

    /** What a summit is known as: its name, in letters that can be drawn or none, and its height where known. */
    record Name(String name, OptionalDouble metres) {
    }

    Optional<Name> of(Summits.Summit summit);
}
