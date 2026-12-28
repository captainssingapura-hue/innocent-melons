package com.example.fxsuite.taxonomy;

/**
 * A leaf: a concrete kind, the only nodes of a tree that are things. Under a branch at any level, never under another
 * leaf. One way such a thing is built is a design of it ({@link Design}).
 *
 * @param <P> the branch it is under
 */
public interface Leaf<P extends Branch> extends Child<P>, Concrete {

    /** Itself. */
    @Override
    default Leaf<?> kind() {
        return this;
    }
}
