package melons.innocent.road.rising;


import java.util.OptionalDouble;

/** How high what a height may be told from is, over the map: the land's to say, as much of it as is known. */
public interface Datum {

    /** How high {@code level} is at a place, in centimetres; nothing, where that is not known. */
    OptionalDouble height(Height.Level level, double x, double z);
}
