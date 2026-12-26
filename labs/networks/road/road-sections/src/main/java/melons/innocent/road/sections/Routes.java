package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Finds the way from one place on a map of roads to another, the shortest there is: over whatever map, and from nothing
 * but what its sections say of themselves. Distances are in centimetres.
 */
public final class Routes {

    /**
     * Somewhere on a map.
     *
     * @param section in which section, by name
     * @param comes   which way one is going there: by which of its ends one came into it
     * @param goes    by which one goes out of it, where that is settled; nothing, where any will do
     * @param along   how far one has come from the end one came in by
     */
    public record Place(String section, String comes, Optional<String> goes, double along) implements Scalar {

        /** One to go on from by whichever end is nearer to where one is going. */
        public Place(final String section, final String comes, final double along) {
            this(section, comes, Optional.empty(), along);
        }
    }

    /** A section gone through on the way: from one of its ends to another, of that from so far on to so far. */
    public record Leg(String section, String comes, String goes, double from, double to) implements Scalar {

        public double length() {
            return to - from;
        }
    }

    /** A way: its legs, one after another, and how long it is. */
    public record Route(List<Leg> legs, double length) implements Scalar {

        public Route {
            legs = List.copyOf(legs);
        }
    }

    /** An end a section is come into by. */
    private record Into(String section, String comes) implements Scalar {
    }

    /** A section gone through, and into which next. */
    private record Through(String goes, double length, Optional<Into> next) implements Scalar {
    }

    /** Come so far, to an end of a section: by which leg, from where. */
    private record Come(Into into, double far, List<Leg> legs) {
    }

    private final MapWorks map;
    private final Map<Into, List<Through>> through = new HashMap<>();

    public Routes(final MapWorks map) {
        this.map = map;
        map.works().forEach((name, works) -> works.comes().forEach(gate -> through.put(new Into(name, gate.road()),
                through(name, works, gate.road()))));
    }

    private List<Through> through(final String section, final Works works, final String comes) {
        return works.ways().stream().filter(way -> way.comes().equals(comes)).map(Way::goes).distinct().map(goes ->
                new Through(goes, works.length(comes, goes), map.next(new Joint(section, goes, works.out(goes))).map(
                        next -> new Into(next.section(), next.road())))).toList();
    }

    /** The shortest way from {@code from} to {@code to}; nothing, where there is none. */
    public Optional<Route> route(final Place from, final Place to) {
        final Into start = into(from);
        final Into end = into(to);
        if (start.equals(end) && from.along() <= to.along() && (from.goes().isEmpty() || to.goes().isEmpty() || from
                .goes().equals(to.goes()))) {
            return Optional.of(route(List.of(), last(to.goes().isPresent() ? to : new Place(to.section(), to.comes(),
                    from.goes(), to.along()), from.along())));
        }
        final PriorityQueue<Come> tried = new PriorityQueue<>(Comparator.comparingDouble(Come::far));
        on(new Come(start, 0, List.of()), from.along(), from.goes(), tried);
        final Set<Into> seen = new HashSet<>();
        while (!tried.isEmpty()) {
            final Come come = tried.poll();
            if (come.into().equals(end)) {
                return Optional.of(route(come.legs(), last(to, 0)));
            }
            if (seen.add(come.into())) {
                on(come, 0, Optional.empty(), tried);
            }
        }
        return Optional.empty();
    }

    private Leg last(final Place to, final double from) {
        return new Leg(to.section(), to.comes(), to.goes().orElseGet(() -> through.get(into(to)).getFirst().goes()),
                from, to.along());
    }

    private Into into(final Place place) {
        final Into into = new Into(place.section(), place.comes());
        if (!through.containsKey(into)) {
            throw new IllegalArgumentException("nothing comes into " + place.section() + " by " + place.comes());
        }
        return into;
    }

    /** On from {@code come}, so far along the section it has come to, by each way out of that, or {@code by} one. */
    private void on(final Come come, final double from, final Optional<String> by, final PriorityQueue<Come> tried) {
        for (final Through one : through.get(come.into())) {
            if (one.next().isPresent() && by.filter(goes -> !goes.equals(one.goes())).isEmpty()) {
                final List<Leg> legs = new ArrayList<>(come.legs());
                legs.add(new Leg(come.into().section(), come.into().comes(), one.goes(), Math.min(from, one.length()),
                        one.length()));
                tried.add(new Come(one.next().get(), come.far() + legs.getLast().length(), legs));
            }
        }
    }

    private Route route(final List<Leg> before, final Leg last) {
        final List<Leg> legs = new ArrayList<>(before);
        legs.add(last);
        double length = 0;
        for (final Leg leg : legs) {
            length += leg.length();
        }
        return new Route(legs, length);
    }
}
