package com.example.fxsuite.baked;

import com.example.fxsuite.taxonomy.Concrete;
import com.example.fxsuite.taxonomy.Taxonomy;

/**
 * A thing asked for: a kind of a tree, or a design of one, made as finely as asked, by the code that makes it as that
 * code is now. A thing kept is taken for what is asked only if it was kept as all of these.
 *
 * @param tree       the tree its kind is of
 * @param thing      what it is
 * @param resolution how finely it is made
 * @param madeBy     what makes it as it is now ({@link Recipe#madeBy})
 */
public record Asked(Taxonomy tree, Concrete thing, Resolution resolution, String madeBy) {

    /** Of its tree, made by something said. */
    public Asked {
        if (!tree.has(thing.kind())) {
            throw new IllegalArgumentException(thing.title() + " is of no kind of " + tree.name());
        }
        if (madeBy.isBlank()) {
            throw new IllegalArgumentException("what makes " + thing.title() + " is not said");
        }
    }
}
