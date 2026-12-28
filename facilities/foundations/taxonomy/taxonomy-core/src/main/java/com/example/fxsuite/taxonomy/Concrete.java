package com.example.fxsuite.taxonomy;

/**
 * What can be made: a kind, which is a leaf of a tree ({@link Leaf}), or a design of one ({@link Design}). A branch
 * only groups others, and is made by nothing.
 */
public interface Concrete extends Node {

    /** The kind it is of: itself, if it is one. */
    Leaf<?> kind();
}
