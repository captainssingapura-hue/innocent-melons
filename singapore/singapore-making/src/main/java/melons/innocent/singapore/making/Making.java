package melons.innocent.singapore.making;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Finding;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.Likeness;
import melons.innocent.singapore.roads.Mapped;
import melons.innocent.singapore.roads.RoadText;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Makes the expressways from an OpenStreetMap extract of them, Overpass XML with each place's geometry, and writes them
 * as the text they are kept as; then says how near they came and what is wrong with them.
 *
 * <pre>mvn -pl singapore-making exec:java -Dexec.args="singapore-expressways.osm expressways.txt"</pre>
 */
public final class Making {

    private static final double KILOMETRE = 100_000;
    private static final double METRE = 100;

    private final Likeness likeness = new Likeness(new Standards(List.of(new CommonStandard())));

    private Making() {
    }

    public static void main(final String[] args) throws Exception {
        new Making().made(new File(args[0]), Path.of(args[1]));
    }

    private void made(final File extract, final Path kept) throws Exception {
        final List<Chain> chains = new Chains().of(new Extract().ways(extract));
        final Meetings meetings = new Meetings(chains);
        final List<Mapped> roads = chains.parallelStream().map(chain -> new Laying().laid(chain,
                meetings.end(chain, true), meetings.end(chain, false), meetings.touches(chain, true),
                meetings.touches(chain, false))).toList();
        final Expressways apart = new Expressways(roads, List.of(), List.of());
        final Map<String, Alignment> lines = roads.stream().collect(Collectors.toMap(r -> r.road().name(),
                r -> likeness.line(r, apart.network())));
        final List<String> unsaid = new ArrayList<>();
        final Expressways whole = new Expressways(roads, meetings.junctions(lines), new Crossings().of(chains, lines,
                meetings, unsaid));
        Files.write(kept, new RoadText().written(whole));
        said(whole, lines, unsaid);
    }

    private void said(final Expressways whole, final Map<String, Alignment> lines, final List<String> unsaid) {
        final Map<Boolean, List<Mapped>> kinds = whole.roads().stream().collect(Collectors.partitioningBy(
                road -> !road.road().name().startsWith("slip")));
        kinds.forEach((main, roads) -> {
            final List<Double> misses = roads.stream().flatMap(r -> likeness.misses(r, lines.get(r.road().name()))
                    .stream()).sorted().toList();
            System.out.printf(Locale.ROOT, "%s: %d roads, %.1f km, %d sections; off by %.2f m at the middle, %.2f m at"
                    + " 95 of 100, %.2f m at most%n", main ? "carriageways" : "slip roads", roads.size(),
                    roads.stream().mapToDouble(r -> r.road().length().orElseThrow()).sum() / KILOMETRE,
                    roads.stream().mapToInt(r -> r.road().sections().size()).sum(),
                    misses.get(misses.size() / 2) / METRE, misses.get(misses.size() * 95 / 100) / METRE,
                    misses.getLast() / METRE);
        });
        whole.roads().stream().sorted(Comparator.comparingDouble(r -> -furthest(r, lines))).limit(12)
                .forEach(r -> System.out.printf(Locale.ROOT, "  %s is %.1f m off at most, %.0f m long%n",
                        r.road().name(), furthest(r, lines) / METRE, r.road().length().orElseThrow() / METRE));
        System.out.printf("%d junctions, %d crossings, %d crossings not said%n", whole.junctions().size(),
                whole.separations().size(), unsaid.size());
        final List<String> problems = whole.network().problems();
        System.out.println(problems.size() + " problems: " + problems.stream().limit(10).toList());
        final List<Finding> findings = new Checks(likeness.standards()).findings(whole.network());
        System.out.println("findings: " + findings.stream().collect(Collectors.groupingBy(f -> (f.road()
                .startsWith("slip") ? "slip " : "main ") + f.kind(), TreeMap::new, Collectors.counting())));
    }

    private double furthest(final Mapped road, final Map<String, Alignment> lines) {
        return likeness.misses(road, lines.get(road.road().name())).stream().mapToDouble(m -> m).max().orElseThrow();
    }
}
