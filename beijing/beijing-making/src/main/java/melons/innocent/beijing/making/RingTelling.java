package melons.innocent.beijing.making;

import melons.innocent.road.mapping.Telling;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * What Beijing's map means by what it says of a ring road. The 2nd, 3rd and 4th Rings are no motorways there but trunk
 * roads, known by their names: the East 2nd Ring, the North, and so on. For now the ring's own carriageways are made,
 * and none of the slip roads and streets.
 *
 * @param named  what is in the name of each side of it, as 二环 is in the 2nd Ring's
 * @param called what it is to be called
 * @param lanes  how many lanes it has where the map does not say
 */
record RingTelling(String named, String called, int lanes) implements Telling {

    /** How fast it may be driven, in km/h, where the map does not say, which is nearly everywhere: our guess. */
    private static final String LIMIT = "80";

    @Override
    public Optional<Map<String, String>> told(final Map<String, String> tags) {
        if (!"trunk".equals(tags.get("highway")) || !tags.getOrDefault("name", "").contains(named)) {
            return Optional.empty();
        }
        final Map<String, String> told = new HashMap<>(tags);
        told.put("highway", "motorway");
        told.put("ref", called);
        told.putIfAbsent("lanes", "" + lanes);
        told.putIfAbsent("maxspeed", LIMIT);
        return Optional.of(told);
    }
}
