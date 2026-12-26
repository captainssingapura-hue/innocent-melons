package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where what is bound to a pair of leaves, one of each of two trees, is looked for: the pair itself, then the
 * same first leaf with each generic leaf above the second, then each generic leaf above the first with the second
 * and its generics in turn. So the first tree's leaf weighs more: what is said of this very kind of the first
 * with any of the second is found before what is said of the first in general with this very kind of the second.
 * It is searched as things run, as {@link Defaults} is for one tree.
 *
 * @param first  the first tree's search
 * @param second the second tree's search
 */
public record Pairing(Defaults first, Defaults second) {

    /** A pairing of two trees. */
    public Pairing(final Taxonomy first, final Taxonomy second) {
        this(new Defaults(first), new Defaults(second));
    }

    /**
     * A pair: a leaf of each tree.
     *
     * @param first  the first tree's leaf
     * @param second the second tree's leaf
     */
    public record Pair(Leaf<?> first, Leaf<?> second) {
    }

    /** Where what is bound to {@code first} with {@code second} is looked for, the nearest first. */
    public List<Pair> sought(final Leaf<?> first, final Leaf<?> second) {
        final List<Pair> sought = new ArrayList<>();
        for (final Leaf<?> one : this.first.sought(first)) {
            for (final Leaf<?> other : this.second.sought(second)) {
                sought.add(new Pair(one, other));
            }
        }
        return List.copyOf(sought);
    }

    /** What {@code bound} holds for {@code first} with {@code second}: the nearest pair bound, if any is. */
    public <T> Optional<T> found(final Leaf<?> first, final Leaf<?> second, final Map<Pair, T> bound) {
        return sought(first, second).stream().filter(bound::containsKey).map(bound::get).findFirst();
    }
}
