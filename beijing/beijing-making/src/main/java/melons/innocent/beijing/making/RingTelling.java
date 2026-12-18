package melons.innocent.beijing.making;

import melons.innocent.road.mapping.Telling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What Beijing's map means by what it says of a ring road. The 2nd, 3rd and 4th Rings are no motorways there but trunk
 * roads, known by their names: the East 2nd Ring, the North, and so on. Its slip roads are whatever only links others
 * thereabouts, one way: they run between the ring and the streets beside it, and turn as sharply as those do. The
 * streets themselves are told of where they go one way.
 *
 * @param named  what is in the name of each side of it, as 二环 is in the 2nd Ring's
 * @param called what it is to be called
 * @param lanes  how many lanes it has where the map does not say; a slip road then has one,
 *               and a street two, or three if it is one of the widest
 */
record RingTelling(String named, String called, int lanes) implements Telling {

    /** How fast it may be driven, in km/h, where the map does not say, which is nearly everywhere: our guess. */
    private static final String LIMIT = "80";
    private static final String LINK = "_link";
    private static final String STREET = "2";
    private static final String WIDEST = "3";
    /** The widest of the streets on the map, and all its main ones. */
    private static final List<String> WIDE = List.of("trunk", "primary");
    private static final List<String> CHIEFS = List.of("trunk", "primary", "secondary");
    /** How wide any shoulder is, in metres: next to nothing, the lanes going nearly up to the barriers. */
    private static final String EDGE = "0.5";

    @Override
    public Optional<Map<String, String>> told(final Map<String, String> tags) {
        final String highway = tags.getOrDefault("highway", "");
        final Map<String, String> told = new HashMap<>(tags);
        told.put(SHOULDER, EDGE);
        if (highway.endsWith(LINK) && "yes".equals(tags.get("oneway"))) {
            told.put("highway", "motorway" + LINK);
            told.put(SHARP, "yes");
            told.putIfAbsent("lanes", "1");
            return Optional.of(told);
        }
        if (!"trunk".equals(highway) || !tags.getOrDefault("name", "").contains(named)) {
            told.putIfAbsent("lanes", WIDE.contains(highway) ? WIDEST : STREET);
            told.put(CHIEF, CHIEFS.contains(highway) ? "yes" : "no");
            return "yes".equals(tags.get("oneway")) && !highway.endsWith(LINK) ? Optional.of(told) : Optional.empty();
        }
        told.put("highway", "motorway");
        told.put("ref", called);
        told.putIfAbsent("lanes", "" + lanes);
        told.putIfAbsent("maxspeed", LIMIT);
        return Optional.of(told);
    }
}
