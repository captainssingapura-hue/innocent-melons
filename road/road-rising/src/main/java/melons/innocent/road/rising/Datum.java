package melons.innocent.road.rising;

import melons.innocent.road.spec.Elevation;

import java.util.OptionalDouble;

/** How high what an elevation may be told from is, over the map: the land's to say, as much of it as is known. */
public interface Datum {

    /** How high {@code level} is at a place, in centimetres; nothing, where that is not known. */
    OptionalDouble height(Elevation.Level level, double x, double z);
}
