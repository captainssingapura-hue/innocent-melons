package melons.innocent.singapore.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Joins stretches into roads: where several meet, the one road that goes on through is a carriageway of one
 * expressway before a slip road, and of those the straightest; every other ends there or begins.
 */
record Chains() implements StatelessFunctionalObject {

    /** How far round a road may turn where it goes on from one stretch to another, in radians. */
    private static final double TURN = Math.toRadians(40);

    /** One stretch going on as another. */
    private record Going(Way in, Way out) {

        double turn() {
            return Math.abs(Math.IEEEremainder(out.heading(true) - in.heading(false), 2 * Math.PI));
        }

        boolean alike() {
            return in != out && in.main() == out.main() && (in.called().equals(out.called()) || in.called().isEmpty()
                    || out.called().isEmpty()) && turn() < TURN;
        }
    }

    List<Chain> of(final List<Way> ways) {
        final Map<String, List<Way>> out = ways.stream().collect(Collectors.groupingBy(w -> w.nodes().getFirst()));
        final Map<Way, Way> next = new HashMap<>();
        final Map<String, List<Way>> in = ways.stream().collect(Collectors.groupingBy(w -> w.nodes().getLast()));
        in.forEach((node, coming) -> coming.stream().flatMap(a -> out.getOrDefault(node, List.of()).stream()
                .map(b -> new Going(a, b))).filter(Going::alike)
                .min(Comparator.comparing((Going g) -> !g.in().main()).thenComparing(Going::turn))
                .ifPresent(going -> next.put(going.in(), going.out())));
        final Set<Way> later = new HashSet<>(next.values());
        final List<List<Way>> joined = new ArrayList<>();
        final Set<Way> taken = new HashSet<>();
        for (final Way way : ways) {
            if (!later.contains(way)) {
                final List<Way> chain = new ArrayList<>();
                for (Way at = way; at != null && taken.add(at); at = next.get(at)) {
                    chain.add(at);
                }
                joined.add(chain);
            }
        }
        return named(joined, ways.size() - taken.size());
    }

    private List<Chain> named(final List<List<Way>> joined, final int left) {
        if (left > 0) {
            throw new IllegalStateException(left + " stretches go round with no end, which no expressway here does");
        }
        joined.sort(Comparator.comparingDouble(ways -> -ways.stream().mapToDouble(Way::length).sum()));
        final Map<String, Integer> used = new HashMap<>();
        return joined.stream().map(ways -> {
            final String called = !ways.getFirst().main() ? "slip" : ways.stream().map(Way::called)
                    .filter(name -> !name.isEmpty()).findFirst().orElse("expressway");
            return new Chain(called + " " + used.merge(called, 1, Integer::sum), ways);
        }).toList();
    }
}
