package melons.innocent.core.aspects;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.Set;

/**
 * What an engine needs to be told of a thing.
 *
 * @param asker   who asks, a leaf of the tree of askers
 * @param aspects the aspects it cannot do without, leaves of the tree of aspects
 */
public record Needs(Leaf<?> asker, Set<Leaf<?>> aspects) {

    public Needs {
        aspects = Set.copyOf(aspects);
    }
}
