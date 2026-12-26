package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How tiles lie one after another in a column, every column alike: how many courses there are, how much of each shows
 * below the next, how far each is tilted from what it is laid on, its lower end resting on the tile below it, in
 * radians, and how far up the lowest one's lower end is.
 */
public record Courses(int count, double exposed, double tilt, double first) implements Scalar {
}
