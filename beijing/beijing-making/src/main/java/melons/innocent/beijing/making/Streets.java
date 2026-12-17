package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.mapping.Likeness;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.survey.Crossroads;
import melons.innocent.road.survey.Meets;
import melons.innocent.road.tracing.Trace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Makes the old city's streets end at junctions where they meet, those done so far, and writes them: Chang'an Avenue
 * from Fuxingmen to Jianguomen, and every street that meets it on the level.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Streets
 *     -Dexec.args="old-city.txt"</pre>
 */
public final class Streets {

    /** The streets whose junctions are made. */
    private static final List<String> DONE = List.of("复兴门内大街", "西长安街", "东长安街",
            "建国门内大街");
    /** What class of road they are. */
    private static final CommonRoad QUICK = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_50);
    /** What streets the map has no name for are called. */
    private static final String UNNAMED = "street";
    /** How near two spots where streets meet are to be one junction, in centimetres. */
    private static final double APART = 3_500;
    /** How near where a junction of some name is one is to be it. */
    private static final double KNOWN = 5_000;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Rings rings = new Rings();

    private Streets() {
    }

    public static void main(final String[] args) throws IOException {
        new Streets().made(Path.of(args[0]));
    }

    private void made(final Path kept) throws IOException {
        final MappedRoads was = rings.second();
        final Layout layout = quick(new Layout(was.network(), standards));
        final Set<String> streets = was.roads().stream().map(Mapped::road).filter(road -> !(road.asked()
                instanceof CommonRoad.Expressway) && !(road.asked() instanceof CommonRoad.Slip)).map(Road::name)
                .collect(Collectors.toCollection(TreeSet::new));
        final Crossroads crossroads = new Crossroads(layout, new Meets(layout, streets, APART).places(streets.stream()
                .filter(street -> DONE.contains(called(street))).collect(Collectors.toCollection(TreeSet::new))),
                this::called, this::known);
        final Network network = crossroads.network();
        final MappedRoads made = new MappedRoads(was.governed(), crossroads.pieces().stream().map(piece -> new Mapped(
                network.road(piece.road().name()).orElseThrow(), real(was, layout, piece))).toList(), network.forks(),
                network.separations(), network.junctions());
        Files.write(kept, rings.written(made));
        network.junctions().forEach(junction -> System.out.println(junction.name() + ": " + junction.arms().stream()
                .map(arm -> arm.name() + " (" + arm.mouths().size() + ")").collect(Collectors.joining(", "))));
        final Layout laid = new Layout(made.network(), standards);
        made.roads().stream().filter(one -> DONE.contains(called(one.road().name().replace(" back", ""))))
                .forEach(one ->
                System.out.printf("%s: %.0f m, off the map's by %.1f m at most%n", one.road().name(), one.road()
                        .length().orElseThrow() / 100, new Likeness().misses(one, laid.lines().get(one.road().name()))
                        .stream().mapToDouble(Double::doubleValue).max().orElseThrow() / 100));
        System.out.println("to be seen to: " + crossroads.said() + "; " + new Soundness(standards).faults(network)
                .stream().filter(fault -> Set.of(Fault.Kind.CORNER, Fault.Kind.FOLDED, Fault.Kind.ASTRAY,
                        Fault.Kind.WITHIN).contains(fault.kind())).map(Fault::said).toList());
    }

    /**
     * {@code layout}, its streets lying as they do, but those that are done as quick as such streets are: one tight
     * place had made all of a street slow, and it is only a part of it now.
     */
    private Layout quick(final Layout layout) {
        final Network network = layout.network();
        return new Layout(new Network(network.governed(), network.roads().stream().map(road -> DONE.contains(called(
                road.name())) ? new Road(road.name(), QUICK, road.governed(), road.headroom(), road.strips(),
                road.start(), road.finish(), road.sections(), road.crossings(), road.carried()) : road).toList(),
                network.junctions(), network.forks(), network.separations(), network.landmarks()), standards,
                layout.lines());
    }

    /** What the street is called that a road is of: nothing, if the map does not say. */
    private String called(final String road) {
        final int number = road.lastIndexOf(' ');
        final String called = number < 0 ? road : road.substring(0, number);
        return called.equals(UNNAMED) ? "" : called;
    }

    private Optional<String> known(final Meets.Place place) {
        return rings.junctions().entrySet().stream().filter(one -> Math.hypot(one.getValue().x() - place.x(),
                one.getValue().z() - place.z()) < KNOWN).map(one -> one.getKey()).findFirst();
    }

    /** As much of the real line as {@code piece} is of its road: from its one end, by what is between, to its other. */
    private Trace real(final MappedRoads was, final Layout layout, final Crossroads.Piece piece) {
        final Mapped mapped = was.roads().stream().filter(one -> one.road().name().equals(piece.was())).findFirst()
                .orElseThrow();
        final Alignment line = layout.lines().get(piece.was());
        if (piece.to() - piece.from() >= line.road().length()) {
            return mapped.real();
        }
        final double[] stations = mapped.real().stations();
        final double scale = line.road().length() / stations[stations.length - 1];
        final List<Trace.Place> places = new ArrayList<>(List.of(at(mapped.real(), stations, piece.from() / scale)));
        for (int k = 0; k < stations.length; k++) {
            if (stations[k] * scale > piece.from() + 1 && stations[k] * scale < piece.to() - 1) {
                places.add(mapped.real().places().get(k));
            }
        }
        places.add(at(mapped.real(), stations, piece.to() / scale));
        return new Trace(places);
    }

    private Trace.Place at(final Trace real, final double[] stations, final double s) {
        int k = 1;
        while (k < stations.length - 1 && stations[k] < s) {
            k++;
        }
        final double on = Math.clamp((s - stations[k - 1]) / (stations[k] - stations[k - 1]), 0, 1);
        final Trace.Place one = real.places().get(k - 1);
        final Trace.Place other = real.places().get(k);
        return new Trace.Place(one.x() + on * (other.x() - one.x()), one.z() + on * (other.z() - one.z()));
    }
}
