package melons.innocent.road.mapping;

import java.util.Map;
import java.util.Optional;

/**
 * What a place's map means by what it says of a stretch of road, put as OpenStreetMap says it of an expressway: a
 * {@code motorway} and its {@code ref} for one of the roads that are to be made, and a {@code motorway_link} for a slip
 * road; anything else is a street. The only thing about a place that making its specification has to be told, but for
 * where it is.
 */
@FunctionalInterface
public interface Telling {

    /** What is said besides, with {@code yes}, of a slip road that turns as sharply as streets do, and is so made. */
    String SHARP = "sharp";
    /** What is said besides, with {@code yes}, of a street that is one of the main ones of a city. */
    String CHIEF = "chief";
    /** How wide the shoulder is away from the median, in metres, where it is not as wide as on most such roads. */
    String SHOULDER = "shoulder:width";

    /** What {@code tags} say of a stretch, put so; nothing, for one that is not to be made. */
    Optional<Map<String, String>> told(Map<String, String> tags);
}
