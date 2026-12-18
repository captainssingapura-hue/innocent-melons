package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;

/**
 * A block as a ray meets it: its box, and how much of a ray's strength passes on through it, from nothing (solid
 * throughout) to all of it (empty). Nothing finer is asked of it.
 */
public record Passing(String name, Bounds box, double passes) {
}
