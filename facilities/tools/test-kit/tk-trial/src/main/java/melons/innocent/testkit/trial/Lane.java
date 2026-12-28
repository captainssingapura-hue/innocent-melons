package melons.innocent.testkit.trial;

import melons.innocent.core.motion.Spot;

/**
 * One lane of the test ground, gone along ahead, from level ground on to level ground again.
 *
 * @param name  what is in it
 * @param start where whatever is tried stands before it, under its own middle
 * @param end   where it has got over it
 */
public record Lane(String name, Spot start, Spot end) {
}
