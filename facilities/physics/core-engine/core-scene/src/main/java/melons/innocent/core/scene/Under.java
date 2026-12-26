package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;

import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * What is attached at one place of the scene or anywhere beneath it: worked out from what each thing is attached to,
 * and kept so that a search need not go through every thing to find it. Only a place with something at or beneath it
 * has one.
 *
 * @param things the things attached there itself
 * @param parts  which of its own parts have something at or beneath them
 * @param round  the box round all of those and whatever is attached to them in turn, in the place's own frame
 */
record Under(SortedSet<String> things, SortedSet<String> parts, Bounds round) {

    Under {
        things = Collections.unmodifiableSortedSet(new TreeSet<>(things));
        parts = Collections.unmodifiableSortedSet(new TreeSet<>(parts));
    }
}
