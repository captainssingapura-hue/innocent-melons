package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** By how many degrees it is warmer than it is of itself, in every month; colder, where that is less than nothing. */
public record Warmer(double by) implements Scalar {
}
