package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * What can be told of a map of roads from its sections: which goes on into which, which are a road's one after another
 * though no road has a list of them, how to go from one end of the map to another, and how high it is anywhere.
 */
public final class MapWorks {

    /** How near two ends are to be one place, in centimetres. */
    private static final double SAME = 1;

    /**
     * Sections gone through one after another.
     *
     * @param steps  each section, by name, and the way gone through it: in on which of its roads, and out on which
     */
    public record Course(List<Step> steps) {

        /** A section gone through. */
        public record Step(String section, Way.Road comes, Way.Road goes) {
        }

        public Course {
            steps = List.copyOf(steps);
        }
    }

    private final RoadMap spec;
    private final Map<String, Works> works = new LinkedHashMap<>();
    private final Map<String, Owned> owned = new HashMap<>();
    private final List<Joint> comes = new ArrayList<>();
    private final List<Joint> goes = new ArrayList<>();

    public MapWorks(final RoadMap spec) {
        this.spec = spec;
        for (final Owned one : spec.sections()) {
            final String name = one.section().name();
            final Works told = one.section().works();
            owned.put(name, one);
            works.put(name, told);
            told.comes().forEach(gate -> comes.add(new Joint(name, gate.road(), gate.end())));
            told.goes().forEach(gate -> goes.add(new Joint(name, gate.road(), gate.end())));
        }
    }

    public RoadMap spec() {
        return spec;
    }

    /** What can be told of each section, by its name. */
    public Map<String, Works> works() {
        return Collections.unmodifiableMap(works);
    }

    public Owned owned(final String section) {
        return owned.get(section);
    }

    /** Where {@code end}, going out of a section, goes on into another: the end that one comes in by. */
    public Optional<Joint> next(final Joint end) {
        return comes.stream().filter(one -> near(one.end().at(), end.end().at())).findFirst();
    }

    /** What goes on into {@code end}, which a section comes in by. */
    public Optional<Joint> before(final Joint end) {
        return goes.stream().filter(one -> near(one.end().at(), end.end().at())).findFirst();
    }

    /** The ends that come in by nothing on the map; and those that go out into nothing. */
    public List<Joint> entries() {
        return comes.stream().filter(end -> before(end).isEmpty()).toList();
    }

    public List<Joint> exits() {
        return goes.stream().filter(end -> next(end).isEmpty()).toList();
    }

    /**
     * The sections {@code road} goes on through, one after another, its own and its intersections': a course for each
     * way of it, from where it comes on to the map to where it goes off it. At a fork it is the road that leads.
     */
    public List<Course> courses(final String road) {
        return entries().stream().filter(end -> owned.get(end.section()).of().equals(new Owned.Owner.OfRoad(road)))
                .map(this::straight).toList();
    }

    private Course straight(final Joint entry) {
        final List<Course.Step> steps = new ArrayList<>();
        Optional<Joint> at = Optional.of(entry);
        while (at.isPresent() && at.get().road() == Way.Road.MAIN && steps.size() <= works.size()) {
            final String section = at.get().section();
            steps.add(new Course.Step(section, Way.Road.MAIN, Way.Road.MAIN));
            at = next(new Joint(section, Way.Road.MAIN, works.get(section).out(Way.Road.MAIN)));
        }
        return new Course(steps);
    }

    /** How to go from {@code entry} to {@code exit}, through the fewest sections; nothing, if there is no way there. */
    public Optional<Course> course(final Joint entry, final Joint exit) {
        final Deque<Course> tried = new ArrayDeque<>();
        final Set<String> seen = new HashSet<>();
        begun(entry, List.of(), tried);
        while (!tried.isEmpty()) {
            final Course course = tried.poll();
            final Course.Step last = course.steps().getLast();
            if (last.section().equals(exit.section()) && last.goes() == exit.road()) {
                return Optional.of(course);
            }
            if (seen.add(last.section() + last.goes())) {
                next(new Joint(last.section(), last.goes(), works.get(last.section()).out(last.goes()))).ifPresent(on ->
                        begun(on, course.steps(), tried));
            }
        }
        return Optional.empty();
    }

    /** On from {@code end}, after {@code before}, by each road its section goes out on. */
    private void begun(final Joint end, final List<Course.Step> before, final Deque<Course> tried) {
        for (final Works.Gate gate : works.get(end.section()).goes()) {
            final List<Course.Step> steps = new ArrayList<>(before);
            steps.add(new Course.Step(end.section(), end.road(), gate.road()));
            tried.add(new Course(steps));
        }
    }

    /** How high each section is that is at a place on the map, by its name: several, where some pass over others. */
    public Map<String, Double> heights(final double x, final double z) {
        final Map<String, Double> heights = new LinkedHashMap<>();
        works.forEach((name, one) -> {
            final OptionalDouble height = one.height(x, z);
            if (height.isPresent()) {
                heights.put(name, height.getAsDouble());
            }
        });
        return heights;
    }

    private boolean near(final Pose one, final Pose other) {
        return Math.abs(one.x() - other.x()) < SAME && Math.abs(one.z() - other.z()) < SAME && Math.abs(one.up()
                - other.up()) < SAME * 100 && Math.abs(Math.IEEEremainder(one.heading() - other.heading(), 360)) < 1;
    }
}
