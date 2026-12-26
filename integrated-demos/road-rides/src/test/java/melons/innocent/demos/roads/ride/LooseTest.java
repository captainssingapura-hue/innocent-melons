package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The motorcycle ridden by its bars and its throttle alone, on no line: out of every junction and fork of the made-up
 * map by every way there is, with nothing in its way; and wherever it is steered, on the road.
 */
@Tag("slow")
class LooseTest {

    private static final double CM = 100;
    /** How fast it is ridden, in metres a second; how many places ahead whoever rides it looks, half a metre each. */
    private static final double SPEED = 3;
    private static final int AHEAD = 7;

    private static final int AT_ONCE = 8;
    private static final int RUNS = 48;

    private final TestRoads roads = new TestRoads();
    private final Riding riding = new Riding(tour(new MapWorks(roads.map())));

    private Ridable tour(final MapWorks map) {
        return new Ridable(map, roads.tour(map), new melons.innocent.demos.roads.ride.Works(roads.works()), 0, 80);
    }

    /** A way out of a junction or a fork: by which lane, and into what. */
    private record Out(String section, Way way, String next) {
    }

    private List<Out> outs(final MapWorks map) {
        final List<Out> outs = new ArrayList<>();
        map.works().forEach((name, works) -> {
            final Set<String> done = new HashSet<>();
            for (final Way way : works instanceof PlainWorks ? List.<Way>of() : works.ways()) {
                map.next(new Joint(name, way.goes(), works.out(way.goes()))).filter(next -> done.add(way.comes()
                        + " to " + way.goes())).ifPresent(next -> outs.add(new Out(name, way, next.section())));
            }
        });
        return outs;
    }

    @Test
    void everyWayOutOfEveryJunctionAndForkCanBeTaken() {
        final List<Out> outs = outs(riding.road().map());
        assertTrue(outs.size() > 400, "and there are many: " + outs.size());
        assertEquals(List.of(), IntStream.range(0, AT_ONCE).parallel().boxed().flatMap(from -> {
            final Rode rode = new Rode();
            return IntStream.iterate(from, k -> k < outs.size(), k -> k + AT_ONCE).mapToObj(outs::get).flatMap(out ->
                    rode.ridden(out).stream());
        }).toList());
    }

    @Test
    void whereverItIsSteeredItIsOnTheRoad() {
        final Set<String> sections = IntStream.range(0, AT_ONCE).parallel().boxed().flatMap(from -> new Rode().about(
                from).stream()).collect(Collectors.toSet());
        assertTrue(sections.size() > 150, "and it was all over: " + sections.size());
    }

    /** Whoever rides, on roads of their own: several do at once. */
    private final class Rode {

        private final MapWorks map = new MapWorks(roads.map());
        private final Surface surface = new Surface(map, 0);
        private final Loose loose = new Loose(surface, new Balance(new Explaining(false)));
        private final Riding way = new Riding(tour(map), riding.read(), riding.bike(), riding.rider());

        /** What went wrong on a way through a section and on into the next. */
        Optional<String> ridden(final Out out) {
            final String name = out.section();
            final Works works = map.works().get(name);
            final Way way = out.way();
            final List<Pose> line = new ArrayList<>(works.path(way, 50));
            final Pose last = line.getLast();
            final double heading = Math.toRadians(last.heading());
            for (int k = 1; k < 30; k++) {
                line.add(new Pose(last.x() + 50 * k * Math.sin(heading), last.z() + 50 * k * Math.cos(heading), last
                        .up(), last.heading()));
            }
            Loose.Stood stood = set(name, way);
            final Set<String> on = new HashSet<>();
            int at = 0;
            for (int step = 0; step < Ridable.RATE * 160 && at < line.size() - 20; step++) {
                final Balanced now = stood.now();
                at = nearest(now, line, at);
                stood = loose.stepped(stood, toward(now, line.get(Math.min(at + AHEAD, line.size() - 1))),
                        new Tick(step, Ridable.RATE));
                on.add(stood.section());
                if (step > 240 && stood.now().speed() < 0.5) {
                    return Optional.of(name + ", " + way + ": stopped at " + stood.now().going().at());
                }
            }
            return on.contains(out.next()) && at >= line.size() - 20 ? Optional.empty() : Optional.of(name + ", " + way
                    + ": it came to " + on + " and not to " + out.next());
        }

        private Loose.Stood set(final String section, final Way way) {
            return loose.loosed(this.way.along(new MapWorks.Course(List.of(new MapWorks.Course.Step(section, way
                    .comes(), way.goes())))).first(1), section);
        }

        /** The place on a line it is nearest to, from {@code from} on and not far. */
        private int nearest(final Balanced now, final List<Pose> line, final int from) {
            int best = from;
            for (int k = from; k < Math.min(line.size(), from + 30); k++) {
                best = far(now, line.get(k)) < far(now, line.get(best)) ? k : best;
            }
            return best;
        }

        private double far(final Balanced now, final Pose to) {
            return Math.hypot(to.x() - now.going().at().across(), to.z() - now.going().at().along()) / CM;
        }

        /** What whoever steers for a place tells it. */
        private Told toward(final Balanced now, final Pose to) {
            final double round = Math.atan2(to.x() - now.going().at().across(), to.z() - now.going().at().along());
            final double off = Math.IEEEremainder(round - Math.toRadians(now.going().heading()), 2 * Math.PI);
            final double wants = 2 * Math.max(now.speed(), 0.5) * Math.sin(Math.clamp(off, -1.5, 1.5)) / Math.max(1,
                    far(now, to));
            return new Told(now.speed() < SPEED ? 0.25 : 0, now.speed() > SPEED * 1.2 ? 0.2 : 0, Math.clamp(wants / now
                    .bike().locked(Math.max(now.speed(), 0.5)), -1, 1), 0, 0);
        }

        /** Somewhere on the tour and on from there, steered by chance: over which sections. */
        Set<String> about(final int which) {
            final Random chance = new Random(which);
            final Set<String> sections = new HashSet<>();
            final List<MapWorks.Course.Step> steps = way.road().course().steps();
            for (int run = 0; run < RUNS / AT_ONCE; run++) {
                final String from = steps.get(chance.nextInt(steps.size())).section();
                Loose.Stood stood = set(from, map.works().get(from).ways().getFirst());
                double steer = 0;
                for (int step = 0; step < Ridable.RATE * 40; step++) {
                    steer = step % 90 == 0 ? chance.nextDouble() * 1.4 - 0.7 : steer;
                    final Balanced before = stood.now();
                    stood = loose.stepped(stood, new Told(before.speed() < 14 ? 0.6 : 0, 0, steer, 0, 0), new Tick(step,
                            Ridable.RATE));
                    held(before, stood);
                    sections.add(stood.section());
                }
            }
            return sections;
        }

        private void held(final Balanced before, final Loose.Stood stood) {
            final var at = stood.now().going().at();
            final double up = at.up() / CM;
            assertTrue(surface.at(stood.section(), at.across() / CM, at.along() / CM, up).filter(there -> Math.abs(there
                    .up() - up) < 0.05).isPresent(), "off the road at " + at + ", " + stood.section());
            assertTrue(at.minus(before.going().at()).length() < 25, "thrown at " + at + ", " + stood.section());
        }
    }
}
