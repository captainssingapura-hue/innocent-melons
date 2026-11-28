package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.physics.existences.Pairing;

import java.util.Map;

/**
 * What engines of one sort are fed, by pair: each feeding bound to a kind of sub-world with a kind of engine, and
 * one to fall back on where nothing is bound to a pair or to any pair more general than it. The pair is looked for
 * through both trees, the nearest first, so a pair said of buildings in general with flying in general serves a
 * block of flats met by a jetpack until something is said of that very pair. Refining one pair touches no other.
 *
 * @param pairing  where a pair is looked for
 * @param bound    the feedings, each by its pair
 * @param fallback the feeding where none is found
 * @param <F>      what the engine is fed
 */
public record Paired<F>(Pairing pairing, Map<Pairing.Pair, Feeding<F>> bound, Feeding<F> fallback) {

    public Paired {
        bound = Map.copyOf(bound);
    }

    /** The feeding for {@code world}'s kind met by an engine of kind {@code engine}. */
    public Feeding<F> of(final Inner world, final Leaf<?> engine) {
        return pairing.found(world.kind(), engine, bound).orElse(fallback);
    }

    /** Whether anything is bound for {@code world}'s kind met by {@code engine}, or the fallback serves. */
    public boolean said(final Inner world, final Leaf<?> engine) {
        return pairing.found(world.kind(), engine, bound).isPresent();
    }
}
