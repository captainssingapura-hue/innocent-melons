package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A stretch of road as OpenStreetMap has it, gone along from its first place to its last.
 *
 * @param tags   what it says of itself
 * @param nodes  its places' names, the same wherever two stretches share a place
 * @param places them, in centimetres
 */
record Way(Map<String, String> tags, List<String> nodes, List<Trace.Place> places) implements Scalar {

    private static final int LANES = 2;
    private static final double METRE = 100;

    Way {
        tags = Map.copyOf(tags);
        nodes = List.copyOf(nodes);
        places = List.copyOf(places);
    }

    /** Whether it is an expressway's carriageway, and not a slip road. */
    boolean main() {
        return "motorway".equals(tags.get("highway"));
    }

    /** Whether it is neither, but a street. */
    boolean street() {
        return !tags.getOrDefault("highway", "").startsWith("motorway");
    }

    /** Whether it is one of the main ones of those. */
    boolean chief() {
        return street() && "yes".equals(tags.get(Telling.CHIEF));
    }

    /** Whether it is the same sort of road as another: both carriageways, both slip roads, or both streets. */
    boolean like(final Way other) {
        return main() == other.main() && street() == other.street();
    }

    /** The expressway it is of, as it is signed, or the street, as it is named; or nothing. */
    String called() {
        if (street()) {
            return tags.getOrDefault("name", "");
        }
        final String ref = tags.get("ref");
        if (ref != null && main()) {
            return ref.split(";")[0];
        }
        final String name = tags.get("name");
        return name == null || !main() ? "" : name;
    }

    /** Whether it is a slip road that turns as sharply as streets do. */
    boolean sharp() {
        return !main() && "yes".equals(tags.get(Telling.SHARP));
    }

    /** How many lanes it has. */
    int lanes() {
        return (int) number("lanes", LANES);
    }

    /** How wide its shoulder is away from the median, in centimetres; below nothing, where that is not said. */
    double shoulder() {
        return METRE * number(Telling.SHOULDER, -1);
    }

    /** How fast it may be driven, in km/h; nothing where it is not said. */
    double limit() {
        return number("maxspeed", 0);
    }

    /** What is over what: the higher over the lower. */
    int layer() {
        return (int) number("layer", tags.containsKey("bridge") ? 1 : tags.containsKey("tunnel") ? -1 : 0);
    }

    /** What carries it, where that is said: a tunnel, a bridge, or nothing. */
    String carried() {
        return tags.containsKey("tunnel") ? "tunnel" : tags.containsKey("bridge") ? "bridge" : "";
    }

    /** The part of it from place {@code from} to place {@code to}. */
    Way part(final int from, final int to) {
        return new Way(tags, nodes.subList(from, to + 1), places.subList(from, to + 1));
    }

    /** The same, beginning at a place of its own, where nothing else ends. */
    Way cut() {
        final List<String> own = new ArrayList<>(nodes);
        own.set(0, own.getFirst() + " again");
        return new Way(tags, own, places);
    }

    /** How long it is. */
    double length() {
        double length = 0;
        for (int k = 1; k < places.size(); k++) {
            length += places.get(k).from(places.get(k - 1));
        }
        return length;
    }

    /** Which way it heads as it starts, or as it ends. */
    double heading(final boolean starting) {
        final Trace.Place from = places.get(starting ? 0 : places.size() - 2);
        final Trace.Place to = places.get(starting ? 1 : places.size() - 1);
        return Math.atan2(to.x() - from.x(), to.z() - from.z());
    }

    private double number(final String tag, final double otherwise) {
        final String said = tags.get(tag);
        return said != null && said.matches("-?\\d+(\\.\\d+)?") ? Double.parseDouble(said) : otherwise;
    }
}
