package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.rising.FlatLand;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Stated;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.survey.Spacing;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Makes the specification of the 2nd Ring and Chang'an Avenue joined, which is kept and built from, and writes it: the
 * ring with the streets that cross it ({@link Crossed}), the avenue with its junctions, and at Fuxingmen and
 * Jianguomen the slip roads from either way of the ring onto the avenue into the city, and from that onto either.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Joined
 *     -Dexec.args="ring-and-avenue.txt"</pre>
 */
public final class Joined {

    private static final double CLEAR = 6.6;
    private static final double RAISED = 1.2;
    private static final double METRE = 100;
    /** The avenue's four roads that go on over the ring, each by the name of the part that is in the city. */
    private static final String WEST_IN = "复兴门内大街 1-1";
    private static final String WEST_OUT = "复兴门内大街 2-3";
    private static final String EAST_IN = "建国门内大街 2-1";
    private static final String EAST_OUT = "建国门内大街 1-2";
    private static final List<List<String>> AVENUE = List.of(List.of("复兴门外大街 2", "复兴门桥 2", WEST_IN),
            List.of(WEST_OUT, "复兴门桥 1", "复兴门外大街 1"), List.of("建国门桥 2", EAST_IN),
            List.of(EAST_OUT, "建国门桥 1"));
    /** The slip roads and streets between it and the ring, whole. */
    private static final List<String> LINKS = List.of("slip 261", "slip 19", "slip 164",
            "复兴门南大街 2", "slip 111", "slip 90", "复兴门北大街 2", "slip 231", "slip 107", "slip 192", "slip 43",
            "slip 94", "slip 81", "slip 49", "slip 194");
    /** What the map has of the way from the avenue round onto the ring going south, and no road was made of. */
    private static final String MISSING = "slip 19 on";
    private static final Trace LEFT_OUT = new Trace(List.of(new Trace.Place(-339_200, 9_900), new Trace.Place(-339_400,
            8_100), new Trace.Place(-339_700, 6_600), new Trace.Place(-340_600, 5_700), new Trace.Place(-341_500,
                    5_100), new Trace.Place(-342_600, 4_400), new Trace.Place(-343_300, 3_600), new Trace.Place(
                            -343_600, 2_600)));

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    private Joined() {
    }

    public static void main(final String[] args) throws IOException {
        new Joined().made(Path.of(args[0]));
    }

    private void made(final Path kept) throws IOException {
        final Network city = new Rings().city().network();
        final Layout layout = new Layout(city, standards);
        final Set<String> avenue = AVENUE.stream().flatMap(List::stream).collect(Collectors.toCollection(TreeSet::new));
        final Crossed crossed = new Crossed(layout, avenue);
        final Knitting knitting = new Knitting(layout);
        crossed.ring().forEach(knitting::with);
        AVENUE.forEach(parts -> knitting.chained(parts.stream().filter(Set.of(WEST_IN, WEST_OUT, EAST_IN, EAST_OUT)
                ::contains).findFirst().orElseThrow(), parts));
        final Set<String> junctions = city.junctions().stream().map(Junction::name).collect(Collectors.toSet());
        city.roads().stream().filter(road -> !avenue.contains(road.name()) && (at(road.start(), junctions)
                || at(road.finish(), junctions))).forEach(road -> knitting.with(road.name()));
        LINKS.forEach(knitting::with);
        linked(knitting);
        final Network joined = with(knitting.network(), crossed.network());
        final Spacing spacing = new Spacing(joined, standards);
        final Network level = spacing.network();
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level, Set.of(),
                new Stated(new Dipping(new Layout(level, standards), crossed.ring(), crossed.level(), Set.of(WEST_IN,
                        WEST_OUT)).elevations(), new FlatLand()));
        Files.write(kept, new Rings().raised(raised.network()));
        System.out.printf("%d roads, %d forks, %d crossings, of which left level %s; not as high as is said %s%n",
                level.roads().size(), level.forks().size(), level.separations().size(), raised.left(), raised.unmet());
        System.out.println("not brought to where they are to be: " + spacing.unmet() + "; wrong between them: "
                + new Soundness(standards).faults(raised.network()).stream().map(Fault::said).toList());
    }

    /** Where the links come out and begin that no fork says; and one from the bridge, once it is past the ring. */
    private void linked(final Knitting knitting) {
        final Traced traced = new Tracer((one, other) -> one == other ? 0 : 1_000, METRE).traced(LEFT_OUT);
        final Carriageways lanes = new Carriageways(Rings.BEIJING.keeps(), METRE / 2);
        knitting.with(new Road(MISSING, new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_20), new Given.Derived<>(),
                new Given.Derived<>(), lanes.strips(1), new End.Placed(traced.start()), new End.Free(), traced.pieces()
                .stream().map(piece -> new Section(piece.length(), lanes.laid(1, 1)).bending(piece.bend())).toList(),
                List.of(), List.of()))
                // the streets they come out on, from there; and the ring's own slip road, as far as the next
                .with("复兴门北大街 1", 0, 57_500).with("复兴门南大街 1", 1_500, Double.POSITIVE_INFINITY).with("slip 6", 0, 32_500)
                .with("建国门南大街 2", 3_800, Double.POSITIVE_INFINITY)
                .joining("slip 261", "复兴门北大街 1").leaving("slip 19", "复兴门北大街 1").joining("slip 19", WEST_IN)
                .joining("slip 111", WEST_IN).leaving("slip 90", WEST_OUT).leaving("slip 107", WEST_OUT, -2_000)
                .joining("slip 107", "slip 19").leaving(MISSING, "slip 19").joining(MISSING, "复兴门南大街 1")
                .joining("slip 94", EAST_IN).leaving("slip 81", EAST_OUT, 1_000)
                .leaving("slip 6", "2nd Ring 2").joining("slip 6", "建国门南大街 2");
    }

    private boolean at(final End end, final Set<String> junctions) {
        return end instanceof End.Gate(final String piece, final String gate) && junctions.contains(piece);
    }

    /** {@code joined}, and those of {@code crossed} that are not in it. */
    private Network with(final Network joined, final Network crossed) {
        final Set<String> names = joined.roads().stream().map(Road::name).collect(Collectors.toSet());
        final Set<String> said = joined.separations().stream().map(Separation::name).collect(Collectors.toSet());
        return new Network(joined.governed(), Stream.concat(joined.roads().stream(), crossed.roads().stream().filter(
                road -> !names.contains(road.name()))).toList(), joined.junctions(), joined.forks(), Stream.concat(
                        joined.separations().stream(), crossed.separations().stream().filter(one -> !said.contains(one
                                .name()))).toList(), List.of());
    }
}
