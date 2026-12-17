package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Finding;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Says of roads made from a map how near they came to the real ones, laid out again from what their specification says
 * and nothing else; and what is wrong with them.
 *
 * @param standards what they are built to
 */
public record Account(Standards standards) implements StatelessFunctionalObject {

    private static final double KILOMETRE = 100_000;
    private static final double METRE = 100;
    private static final double NOSE = 150;

    /** Says so of {@code whole}, and how many crossings are {@code unsaid} of it. */
    public void said(final MappedRoads whole, final List<String> unsaid) {
        final List<String> problems = whole.network().problems();
        System.out.println(problems.size() + " problems: " + problems.stream().limit(8).toList());
        final Layout layout = new Layout(whole.network(), standards);
        System.out.printf("%d of %d roads laid out from what they say; %d forks, %d crossings, %d not said%n",
                layout.lines().size(), whole.roads().size(), whole.forks().size(), whole.separations().size(),
                unsaid.size());
        whole.roads().stream().collect(Collectors.groupingBy(road -> sort(road.road()), TreeMap::new, Collectors
                .toList())).forEach((sort, roads) -> near(sort, roads, layout));
        whole.roads().stream().sorted(Comparator.comparingDouble(road -> -furthest(road, layout))).limit(10)
                .forEach(road -> System.out.printf(Locale.ROOT, "  %s is %.1f m off at most, %.0f m long%n",
                        road.road().name(), furthest(road, layout) / METRE,
                        road.road().length().orElseThrow() / METRE));
        forks(whole, layout);
        System.out.println("findings: " + new Checks(standards).findings(whole.network()).stream()
                .collect(Collectors.groupingBy((Finding f) -> sort(whole.network().road(f.road()).orElseThrow()) + " "
                        + f.kind(), TreeMap::new, Collectors.counting())));
    }

    private String sort(final Road road) {
        return road.asked() instanceof CommonRoad.Expressway ? "carriageways" : road.asked() instanceof CommonRoad.Slip
                ? "slip roads" : "streets";
    }

    private void near(final String what, final List<Mapped> roads, final Layout layout) {
        if (roads.isEmpty()) {
            return;
        }
        final List<Double> misses = roads.stream().flatMap(road -> misses(road, layout).stream()).sorted().toList();
        System.out.printf(Locale.ROOT, "%s: %d roads, %.1f km, %d sections; off by %.2f m at the middle, %.2f m at 95"
                + " of 100, %.2f m at most%n", what, roads.size(), roads.stream().mapToDouble(r -> r.road().length()
                .orElseThrow()).sum() / KILOMETRE, roads.stream().mapToInt(r -> r.road().sections().size()).sum(),
                misses.get(misses.size() / 2) / METRE, misses.get(misses.size() * 95 / 100) / METRE,
                misses.getLast() / METRE);
    }

    private void forks(final MappedRoads whole, final Layout layout) {
        if (whole.forks().isEmpty()) {
            return;
        }
        final TreeMap<String, Integer> shared = new TreeMap<>();
        final List<Double> noses = new ArrayList<>();
        int never = 0;
        for (final Fork fork : whole.forks()) {
            final Forked forked = layout.forked(fork).orElseThrow();
            final int lanes = forked.shared();
            shared.merge(lanes < 0 || lanes > forked.lanes() ? "not agreeing" : lanes == 0 ? "handed over"
                    : "shared", 1, Integer::sum);
            final Alignment branch = layout.lines().get(forked.branch().road().name());
            final var nose = new Parting(forked, branch).nose(NOSE);
            nose.ifPresent(at -> noses.add(at.out()));
            never += nose.isEmpty() ? 1 : 0;
        }
        noses.sort(null);
        System.out.printf(Locale.ROOT, "lanes at forks: %s; parted after %.0f m at the middle, %.0f m at 95 of 100; %d"
                + " never%n", shared, noses.get(noses.size() / 2) / METRE, noses.get(noses.size() * 95 / 100) / METRE,
                never);
        final List<Double> off = layout.joined().stream().map(Layout.Joined::off).sorted().toList();
        final List<Double> aside = layout.joined().stream().map(j -> Math.abs(j.aside())).sorted().toList();
        System.out.printf(Locale.ROOT, "%d roads join another: out by %.2f m at the middle, %.2f m at 95 of 100, %.1f m"
                + " at most; aside by %.2f degrees, %.2f, %.1f%n", off.size(), off.get(off.size() / 2) / METRE,
                off.get(off.size() * 95 / 100) / METRE, off.getLast() / METRE, aside.get(aside.size() / 2),
                aside.get(aside.size() * 95 / 100), aside.getLast());
    }

    private double furthest(final Mapped road, final Layout layout) {
        return misses(road, layout).stream().mapToDouble(m -> m).max().orElse(0);
    }

    private List<Double> misses(final Mapped road, final Layout layout) {
        return new Likeness().misses(road, layout.lines().get(road.road().name()));
    }
}
