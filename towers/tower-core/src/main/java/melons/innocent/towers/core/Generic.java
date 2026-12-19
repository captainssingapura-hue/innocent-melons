package melons.innocent.towers.core;

import melons.innocent.core.attributes.Attribute;

/**
 * A generic kind of building, as whatever stands buildings, sets them on groundwork or puts them in a scene knows
 * one: every building of the kind is an existence given a few attributes, from which the rest is worked out. A
 * tower is one kind, a row of shop houses another; whoever takes a generic building asks only what is said here,
 * and never which kind it is. Besides what anything that stands answers, a building says the lines its structure
 * stands on and where it bears on what is under it.
 */
public interface Generic extends Standable {

    /** The lines its structure stands on and the levels of its floors: a {@link Skeleton}. */
    Attribute skeleton();

    /** Where it bears on what is under it: a {@link Bearings}. */
    Attribute bears();
}
