package melons.innocent.maps.land;

import java.util.OptionalDouble;

/**
 * A named place of a land.
 *
 * @param name   it
 * @param x      how far east of the land's middle, in metres
 * @param z      how far north
 * @param metres how high over the sea it is said to be, if it is said
 */
public record Spot(String name, double x, double z, OptionalDouble metres) {
}
