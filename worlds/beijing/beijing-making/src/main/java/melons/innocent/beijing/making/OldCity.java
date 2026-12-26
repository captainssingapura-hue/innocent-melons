package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Crossroads;
import melons.innocent.road.survey.Meets;
import melons.innocent.road.tracing.Trace;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The old city's streets as they were made from the map, each from end to end, to be cut where they meet. */
final class OldCity {

    /** How far round a street made for so many km/h bends at its tightest, for each squared, in centimetres. */
    private static final double ROUND = 4;
    /** How near two spots where streets meet are to be one junction, in centimetres. */
    private static final double APART = 3_500;
    /** How near where a junction of some name is one is to be it. */
    private static final double KNOWN = 5_000;
    /** How near the ring a street is that runs beside it; how much of it does; and how little it turns from it. */
    private static final double BESIDE = 13_000;
    private static final double MOSTLY = 0.6;
    private static final double ALONG = 0.85;
    private static final double EVERY = 5_000;

    private final Standards standards = new BeijingDefaults().standards();
    private final Map<String, Trace.Place> junctions = new Rings().junctions();
    private final MappedRoads was;
    private final Layout layout;

    OldCity(final MappedRoads was) {
        this.was = was;
        this.layout = new Layout(was.network(), standards);
    }

    Layout layout() {
        return layout;
    }

    /** Every street, by name. */
    Set<String> streets() {
        return was.roads().stream().map(Mapped::road).filter(this::street).map(Road::name).collect(
                Collectors.toCollection(TreeSet::new));
    }

    /** Those that do not run beside the ring. */
    Set<String> avenues() {
        final List<Pose> ring = was.roads().stream().map(Mapped::road).filter(road -> road.asked()
                instanceof CommonRoad.Expressway).flatMap(road -> along(road.name()).stream()).toList();
        return streets().stream().filter(street -> {
            final List<Pose> along = along(street);
            return along.stream().filter(at -> ring.stream().anyMatch(there -> Math.hypot(there.x() - at.x(), there.z()
                    - at.z()) < BESIDE && Math.abs(Math.cos(Math.toRadians(there.heading() - at.heading()))) > ALONG))
                    .count() < MOSTLY * along.size();
        }).collect(Collectors.toCollection(TreeSet::new));
    }

    private List<Pose> along(final String road) {
        final Alignment line = layout.lines().get(road);
        final int steps = (int) Math.max(1, Math.ceil(line.road().length() / EVERY));
        return Stream.iterate(0, k -> k + 1).limit(steps + 1).map(k -> line.at(line.road().length() * k / steps))
                .toList();
    }

    /** {@code streets} ending at junctions wherever any two of them meet. */
    Crossroads crossroads(final Set<String> streets) {
        return new Crossroads(corners(), new Meets(layout, streets, APART).places(streets), (road, s) -> was.names()
                .at(road, s).orElse(""), this::known, this::suited);
    }

    private boolean street(final Road road) {
        return !(road.asked() instanceof CommonRoad.Expressway) && !(road.asked() instanceof CommonRoad.Slip);
    }

    /** Its streets lying as they do, but each corner of theirs as wide as a main street's. */
    private Layout corners() {
        final Network network = layout.network();
        return new Layout(new Network(network.governed(), network.roads().stream().map(road -> street(road)
                ? asked(road, new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.KMH_50)) : road)
                .toList(), network.junctions(), network.forks(), network.separations(), network.landmarks()), standards,
                layout.lines());
    }

    /** {@code road} made for as many km/h as its tightest bend lets it: one had made all of a long street slow. */
    private Road suited(final Road road) {
        if (!street(road)) {
            return road;
        }
        final double tightest = road.sections().stream().mapToDouble(section -> 1 / Math.max(1e-9, Math.abs(section
                .bend().curvature()))).min().orElseThrow();
        return new Camber().unsaid(asked(road, Stream.of(CommonRoad.Street.Speed.KMH_50, CommonRoad.Street.Speed.KMH_40,
                CommonRoad.Street.Speed.KMH_30).map(speed -> (CommonRoad) new CommonRoad.Street(
                        CommonRoad.Role.ARTERIAL, speed)).filter(one -> ROUND * one.speed() * one.speed() < tightest)
                .findFirst().orElse(new CommonRoad.Lane(CommonRoad.Lane.Speed.KMH_20))));
    }

    private Road asked(final Road road, final CommonRoad asked) {
        return new Road(road.name(), asked, road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), road.sections(), road.crossings(), road.carried());
    }

    private Optional<String> known(final Meets.Place place) {
        return junctions.entrySet().stream().filter(one -> Math.hypot(one.getValue().x() - place.x(),
                one.getValue().z() - place.z()) < KNOWN).map(one -> one.getKey()).findFirst();
    }
}
