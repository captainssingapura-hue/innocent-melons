package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
        public record Step(String section, String comes, String goes) {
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
        return nearest(comes, end);
    }

    /** What goes on into {@code end}, which a section comes in by. */
    public Optional<Joint> before(final Joint end) {
        return nearest(goes, end);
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
     * way of it, from where it comes on to the map to where it goes off it. At a fork it is the road that leads; at a
     * junction it goes out where a section of its own goes on, straight on if there are two. One that goes round has
     * a course for each way round, from some section of it back to that.
     */
    public List<Course> courses(final String road) {
        final Owned.Owner of = new Owned.Owner.OfRoad(road);
        // a branch that nothing comes to is not the road coming on to the map: it is gone along from the road
        final List<Course> courses = new ArrayList<>(entries().stream().filter(end ->
                owned.get(end.section()).of().equals(of) && !end.road().equals(Way.BRANCH)).map(end -> straight(road,
                        end)).toList());
        final Set<List<String>> gone = new HashSet<>();
        courses.forEach(course -> course.steps().forEach(step -> gone.add(List.of(step.section(), step.comes()))));
        // what is left of it goes round, and comes on to the map nowhere
        for (final Joint end : comes) {
            if (owned.get(end.section()).of().equals(of) && !end.road().equals(Way.BRANCH) && !gone
                    .contains(List.of(end.section(), end.road()))) {
                final Course course = straight(road, end);
                course.steps().forEach(step -> gone.add(List.of(step.section(), step.comes())));
                courses.add(course);
            }
        }
        // one that begins where another comes to in going on is the rest of that
        courses.removeIf(one -> courses.stream().anyMatch(other -> other.steps().indexOf(one.steps().getFirst()) > 0
                && !one.steps().contains(other.steps().getFirst())));
        return List.copyOf(courses);
    }

    private Course straight(final String road, final Joint entry) {
        final List<Course.Step> steps = new ArrayList<>();
        Optional<Joint> at = Optional.of(entry);
        while (at.isPresent() && !at.get().road().equals(Way.BRANCH)) {
            final Joint in = at.get();
            // a road for both ways may be come by again, the other way; and a junction by another of its mouths
            final boolean back = in.road().equals(Way.AGAINST);
            final boolean meets = works.get(in.section()) instanceof JunctionWorks;
            if (steps.stream().anyMatch(step -> step.section().equals(in.section()) && (meets ? step.comes().equals(
                    in.road()) : step.comes().equals(Way.AGAINST) == back))) {
                break;
            }
            final String on = back ? Way.AGAINST : Way.MAIN;
            final Optional<Joint> out = works.get(in.section()) instanceof JunctionWorks junction ? through(road, in,
                    junction) : Optional.of(new Joint(in.section(), on, works.get(in.section()).out(on)));
            if (out.isEmpty()) {
                break;
            }
            steps.add(new Course.Step(in.section(), in.road(), out.get().road()));
            at = next(out.get());
        }
        return new Course(steps);
    }

    /** Where {@code road}, come into {@code junction} by {@code in}, goes out of it; nothing, if it goes no further. */
    private Optional<Joint> through(final String road, final Joint in, final JunctionWorks junction) {
        return junction.goes().stream().filter(gate -> junction.ways().stream().anyMatch(way -> way.comes().equals(in
                .road()) && way.goes().equals(gate.road()))).map(gate -> new Joint(in.section(), gate.road(),
                        gate.end()))
                .filter(out -> next(out).filter(on -> owned.get(on.section()).of().equals(new Owned.Owner.OfRoad(road)))
                        .isPresent()).min(Comparator.comparingDouble(out -> Math.abs(Math.IEEEremainder(out.end().at()
                                .heading() - in.end().at().heading(), 360))));
    }

    /** How to go from {@code entry} to {@code exit}, through the fewest sections; nothing, if there is no way there. */
    public Optional<Course> course(final Joint entry, final Joint exit) {
        final Deque<Course> tried = new ArrayDeque<>();
        final Set<String> seen = new HashSet<>();
        begun(entry, List.of(), tried);
        while (!tried.isEmpty()) {
            final Course course = tried.poll();
            final Course.Step last = course.steps().getLast();
            if (last.section().equals(exit.section()) && last.goes().equals(exit.road())) {
                return Optional.of(course);
            }
            if (seen.add(last.section() + last.goes())) {
                next(new Joint(last.section(), last.goes(), works.get(last.section()).out(last.goes()))).ifPresent(on ->
                        begun(on, course.steps(), tried));
            }
        }
        return Optional.empty();
    }

    /** On from {@code end}, after {@code before}, by each end of its section that there is a way to from there. */
    private void begun(final Joint end, final List<Course.Step> before, final Deque<Course> tried) {
        works.get(end.section()).ways().stream().filter(way -> way.comes().equals(end.road())).map(Way::goes).distinct()
                .forEach(out -> {
                    final List<Course.Step> steps = new ArrayList<>(before);
                    steps.add(new Course.Step(end.section(), end.road(), out));
                    tried.add(new Course(steps));
                });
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

    /** Every height there is road at over a place on the map, the lowest first. */
    public List<Double> levels(final double x, final double z) {
        return works.values().stream().flatMap(one -> one.heights(x, z).stream()).sorted().toList();
    }

    /**
     * Which of {@code ends} is where {@code end} is: the nearest, for a section may be shorter than ends may be off.
     */
    private Optional<Joint> nearest(final List<Joint> ends, final Joint end) {
        return ends.stream().filter(one -> near(one.end().at(), end.end().at())).min(Comparator.comparingDouble(one ->
                Math.abs(one.end().at().x() - end.end().at().x()) + Math.abs(one.end().at().z() - end.end().at().z())));
    }

    private boolean near(final Pose one, final Pose other) {
        return Math.abs(one.x() - other.x()) < SAME && Math.abs(one.z() - other.z()) < SAME && Math.abs(one.up()
                - other.up()) < SAME * 100 && Math.abs(Math.IEEEremainder(one.heading() - other.heading(), 360)) < 1;
    }
}
