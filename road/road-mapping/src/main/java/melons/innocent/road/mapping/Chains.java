package melons.innocent.road.mapping;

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
 * expressway before a slip road, and of those the straightest, or of streets the widest; every other ends there or
 * begins. One that goes round
 * with no end, as a ring road does, is cut open.
 */
record Chains() implements StatelessFunctionalObject {

    /** How far round a road may turn where it goes on from one stretch to another, in radians. */
    private static final double TURN = Math.toRadians(40);

    /** One stretch going on as another. */
    private record Going(Way in, Way out) {

        double turn() {
            return Math.abs(Math.IEEEremainder(out.heading(true) - in.heading(false), 2 * Math.PI));
        }

        /** The fewer lanes a street comes with, and goes on with, the less it is the one that goes through. */
        int narrow() {
            return in.street() ? -in.lanes() - out.lanes() : 0;
        }

        boolean alike() {
            return in != out && in.like(out) && (in.called().equals(out.called()) || in.called().isEmpty()
                    || out.called().isEmpty()) && turn() < TURN;
        }
    }

    List<Chain> of(final List<Way> ways) {
        final Map<String, List<Way>> out = ways.stream().collect(Collectors.groupingBy(w -> w.nodes().getFirst()));
        final Map<Way, Way> next = new HashMap<>();
        final Map<String, List<Way>> in = ways.stream().collect(Collectors.groupingBy(w -> w.nodes().getLast()));
        in.forEach((node, coming) -> coming.stream().flatMap(a -> out.getOrDefault(node, List.of()).stream()
                .map(b -> new Going(a, b))).filter(Going::alike)
                .min(Comparator.comparing((Going g) -> !g.in().main()).thenComparing(Going::narrow)
                        .thenComparing(Going::turn))
                .ifPresent(going -> next.put(going.in(), going.out())));
        final Set<Way> later = new HashSet<>(next.values());
        final List<Joined> joined = new ArrayList<>();
        final Set<Way> taken = new HashSet<>();
        for (final Way way : ways) {
            if (!later.contains(way)) {
                joined.add(new Joined(joined(way, next, taken), false));
            }
        }
        final Rounds rounds = new Rounds(next, in, out);
        for (final Way way : ways) {
            if (!taken.contains(way)) {
                final List<Way> round = joined(rounds.cut(way), next, taken);
                round.set(0, round.getFirst().cut());
                joined.add(new Joined(round, true));
            }
        }
        return named(joined);
    }

    /** {@code way} and all it goes on as, none of them {@code taken} before. */
    private List<Way> joined(final Way way, final Map<Way, Way> next, final Set<Way> taken) {
        final List<Way> chain = new ArrayList<>();
        for (Way at = way; at != null && taken.add(at); at = next.get(at)) {
            chain.add(at);
        }
        return chain;
    }

    /** Stretches joined; and whether they go round. */
    private record Joined(List<Way> ways, boolean round) {
    }

    /** Stretches that go round, each the next of another, with no beginning among them. */
    private record Rounds(Map<Way, Way> next, Map<String, List<Way>> in, Map<String, List<Way>> out) {

        /** Where to cut the round that {@code way} is of: where nothing leaves or joins, and it is straightest. */
        Way cut(final Way way) {
            final List<Going> round = new ArrayList<>();
            Way at = way;
            do {
                round.add(new Going(at, next.get(at)));
                at = next.get(at);
            } while (at != way);
            return round.stream().min(Comparator.comparing((Going going) -> meets(going.out().nodes().getFirst()))
                    .thenComparing(Going::turn)).orElseThrow().out();
        }

        private boolean meets(final String node) {
            return in.getOrDefault(node, List.of()).size() + out.getOrDefault(node, List.of()).size() > 2;
        }
    }

    private List<Chain> named(final List<Joined> joined) {
        joined.sort(Comparator.comparingDouble(one -> -one.ways().stream().mapToDouble(Way::length).sum()));
        final Map<String, Integer> used = new HashMap<>();
        return joined.stream().map(one -> {
            final List<Way> ways = one.ways();
            final boolean street = ways.getFirst().street();
            final String called = !street && !ways.getFirst().main() ? "slip" : ways.stream().map(Way::called)
                    .filter(name -> !name.isEmpty()).findFirst().orElse(street ? "street" : "expressway");
            return new Chain(called + " " + used.merge(called, 1, Integer::sum), ways, one.round());
        }).toList();
    }
}
