package melons.innocent.road.sections.town;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Mouth;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Requirement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What has been laid out of the map so far: its sections, whose they are, and the ends that more is to go on from. */
final class Laid {

    private final Map<String, Road> roads = new LinkedHashMap<>();
    private final List<Intersection> intersections = new ArrayList<>();
    private final List<Owned> sections = new ArrayList<>();
    private final Map<String, End> ends = new LinkedHashMap<>();

    void road(final String name, final Requirement asked) {
        roads.putIfAbsent(name, new Road(name, asked));
    }

    void intersection(final Intersection crossing) {
        intersections.add(crossing);
    }

    /** More sections; where one is a junction, its mouths are ends of the place it is of. */
    void add(final List<Owned> more) {
        sections.addAll(more);
        for (final Owned one : more) {
            if (one.section() instanceof JunctionSection junction) {
                for (final Mouth mouth : junction.mouths()) {
                    end(one.of().name(), mouth.name(), mouth.end());
                }
            }
        }
    }

    /** {@code road} cut into sections, its {@code forks} on it; the ends of those are the road's, by what is said. */
    void cut(final Trace road, final List<Trace.Forked> forks, final Owned.Owner of) {
        final Trace.Cut cut = road.cut(forks, of);
        sections.addAll(cut.sections());
        cut.branches().forEach((where, end) -> end(road.name(), where, end));
    }

    void end(final String of, final String called, final End end) {
        ends.put(of + ": " + called, end);
    }

    End end(final String of, final String called) {
        final End end = ends.get(of + ": " + called);
        if (end == null) {
            throw new IllegalArgumentException("nothing is laid yet that is " + called + " at " + of);
        }
        return end;
    }

    /** The ends of the forks of {@code road}, by what is said of each. */
    Map<String, End> ends(final String road) {
        final Map<String, End> of = new LinkedHashMap<>();
        ends.forEach((name, end) -> {
            if (name.startsWith(road + ": ")) {
                of.put(name.substring(road.length() + 2), end);
            }
        });
        return of;
    }

    RoadMap map() {
        return new RoadMap(List.copyOf(roads.values()), intersections, sections);
    }
}
