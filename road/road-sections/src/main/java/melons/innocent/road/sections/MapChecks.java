package melons.innocent.road.sections;

import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Whether a map of roads is sound, told in numbers from its specification: its sections meet, share no ground and are
 * each of what they should be; its roads go on through; each section can be driven; and nothing stands across a lane.
 */
public final class MapChecks {

    /** How far off each other two ends may be that meet: in centimetres, and degrees or percent. */
    private static final double MEETS = 0.1;
    private static final double TURNS = 0.01;
    private static final double BENDS = 1e-7;
    /** How far round a road that has a gap in it may turn over the gap, in degrees. */
    private static final double ABOUT = 45;
    /** How fast a junction is turned in, and gone straight through, in km/h. */
    private static final double TURNING = 20;
    private static final double THROUGH = 30;

    private final MapWorks map;
    private final Together together;
    private final Function<Requirement, Rules> standard;

    /** For {@code map}, its classes of road answered for by {@code standard}. */
    public MapChecks(final MapWorks map, final Function<Requirement, Rules> standard) {
        this.map = map;
        this.together = new Together(map);
        this.standard = standard;
    }

    /** Whatever is wrong, each in words. */
    public List<String> found() {
        final List<String> found = new ArrayList<>();
        found.addAll(meeting());
        found.addAll(together.sharing());
        found.addAll(owned());
        found.addAll(whole());
        found.addAll(driven());
        found.addAll(together.across());
        return found;
    }

    /** What is wrong where sections are near each other. */
    public Together together() {
        return together;
    }

    /** Ends that come together and do not agree: in place, height, heading, slope, fall, bend or lanes. */
    public List<String> meeting() {
        final List<String> found = new ArrayList<>();
        map.works().forEach((name, works) -> works.goes().forEach(gate -> map.next(new Joint(name, gate.road(), gate
                .end())).ifPresent(next -> {
                    final End one = gate.end();
                    final End other = next.end();
                    final boolean agree = StrictMath.hypot(one.at().x() - other.at().x(), one.at().z() - other.at().z())
                            < MEETS && Math.abs(one.at().up() - other.at().up()) < MEETS && Math.abs(Math.IEEEremainder(
                                    one.at().heading() - other.at().heading(), 360)) < TURNS && Math.abs(one.slope()
                                            .percent() - other.slope().percent()) < TURNS && Math.abs(one.fall()
                                                    .percent() - other.fall().percent()) < TURNS && Math.abs(one.bend()
                                                            .value() - other.bend().value()) < BENDS && one.lanes()
                                                                    .equals(other.lanes());
                    if (!agree) {
                        found.add(name + " does not meet " + next.section() + ": " + one + " and " + other);
                    }
                })));
        return found;
    }

    /**
     * Sections that are of the wrong thing: one with two ends on a road's way through is that road's, and any other an
     * intersection's.
     */
    public List<String> owned() {
        final List<String> found = new ArrayList<>();
        final Set<String> through = new HashSet<>();
        for (final Road road : map.spec().roads()) {
            for (final MapWorks.Course course : map.courses(road.name())) {
                for (final MapWorks.Course.Step step : course.steps()) {
                    through.add(step.section());
                    final boolean plain = map.works().get(step.section()) instanceof PlainWorks;
                    if (plain != map.owned(step.section()).of().equals(new Owned.Owner.OfRoad(road.name()))) {
                        found.add(step.section() + " is on " + road.name() + ", and is of " + map.owned(step.section())
                                .of().name());
                    }
                }
            }
        }
        map.spec().sections().stream().filter(one -> one.of() instanceof Owned.Owner.OfRoad && !through.contains(one
                .section().name())).forEach(one -> found.add(one.section().name() + " is of " + one.of().name()
                        + ", and not on its way through"));
        return found;
    }

    /**
     * Roads with a gap in them: that come to an end and begin again further on, going the same way; or that end at a
     * section of an intersection, which something is to go on from.
     */
    public List<String> whole() {
        final List<String> found = new ArrayList<>();
        for (final Road road : map.spec().roads()) {
            final List<MapWorks.Course> courses = map.courses(road.name());
            if (courses.isEmpty()) {
                found.add(road.name() + " has no sections that it comes on to the map by");
            }
            for (final MapWorks.Course course : courses) {
                final MapWorks.Course.Step last = course.steps().getLast();
                final End end = map.works().get(last.section()).out(last.goes());
                if (map.next(new Joint(last.section(), last.goes(), end)).filter(on -> on.section().equals(course
                        .steps().getFirst().section())).isPresent()) {
                    continue; // it goes round, and on into itself
                }
                if (!map.owned(last.section()).of().equals(new Owned.Owner.OfRoad(road.name()))) {
                    found.add(road.name() + " ends at " + last.section());
                }
                courses.stream().map(other -> other.steps().getFirst()).filter(first -> ahead(end, map.works().get(first
                        .section()).in(first.comes()))).forEach(first -> found.add(road.name() + " ends at " + last
                                .section() + ", and begins again at " + first.section()));
            }
        }
        return found;
    }

    /** Whether a road that ends at {@code one} would come to {@code other} if it went on about as it goes. */
    private boolean ahead(final End one, final End other) {
        final double way = StrictMath.toRadians(one.at().heading());
        final double dx = other.at().x() - one.at().x();
        final double dz = other.at().z() - one.at().z();
        final double on = dx * StrictMath.sin(way) + dz * StrictMath.cos(way);
        final double aside = Math.abs(dx * StrictMath.cos(way) - dz * StrictMath.sin(way));
        return on > 0 && aside < on / 2 && Math.abs(Math.IEEEremainder(other.at().heading() - one.at().heading(), 360))
                < ABOUT;
    }

    /** What its standards do not allow, section by section. */
    public List<String> driven() {
        final List<String> found = new ArrayList<>();
        map.works().forEach((name, works) -> {
            if (works instanceof JunctionWorks junction) {
                new JunctionChecks(steepest(name, junction), TURNING, THROUGH).of(junction).forEach(one ->
                        found.add(name + ": " + one.said()));
                return;
            }
            final Rules main = standard.apply(asked(new Joint(name, Way.MAIN, works.out(Way.MAIN)), true));
            final Rules branch = works instanceof ForkWorks fork ? standard.apply(asked(new Joint(name, Way.BRANCH,
                    fork.branch()), fork.spec().kind() == ForkSection.Kind.PARTING)) : main;
            new WorksChecks(main, branch).of(works).forEach(one -> found.add(name + ": " + one.said()));
        });
        return found;
    }

    /** How steep the steepest of the roads that come to a junction may be. */
    private double steepest(final String name, final JunctionWorks junction) {
        return junction.spec().mouths().stream().mapToDouble(mouth -> standard.apply(asked(new Joint(name, mouth.name(),
                mouth.end()), !mouth.in())).falls().steepest()).max().orElseThrow();
    }

    /** What class of road goes on from an end: a fork has none of its own, but each of its roads goes on as one. */
    private Requirement asked(final Joint end, final boolean out) {
        Joint at = end;
        for (int k = 0; k <= map.works().size(); k++) {
            if (map.works().get(at.section()) instanceof PlainWorks) {
                break;
            }
            final Optional<Joint> on = out ? map.next(at) : map.before(at);
            if (on.isEmpty()) {
                break;
            }
            final Works works = map.works().get(on.get().section());
            if (works instanceof JunctionWorks) {
                break;
            }
            at = new Joint(on.get().section(), on.get().road(), out ? works.out(Way.MAIN) : works.in(Way.MAIN));
        }
        return map.spec().asked(map.owned(at.section()));
    }
}
