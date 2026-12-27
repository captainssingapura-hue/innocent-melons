package melons.innocent.core.visibility;

import melons.innocent.core.index.Bounds;

/**
 * A part of the world that is asked about: what is near someone, what they look toward. It is asked of boxes alone,
 * and may be wrong one way only: a box it cannot be sure of lies partly in it, and never out of it.
 */
public interface Region {

    /** How {@code box} lies to it. */
    Lying lying(Bounds box);
}
