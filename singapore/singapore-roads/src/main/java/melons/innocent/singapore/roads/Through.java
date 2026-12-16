package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The slip roads that lead from one expressway to another, and not to a street: for each carriageway and each of
 * another expressway that can be gone on to from it, driving forwards, by a few slip roads one after another, the
 * shortest such way.
 *
 * @param layout the roads
 */
record Through(Layout layout) implements Scalar {

    /** How many slip roads such a way has, at most: more go by way of streets. */
    private static final int MANY = 4;

    /** Their names, between the {@code ways}, which are carriageways. */
    Set<String> of(final Set<String> ways) {
        final Map<String, List<Turn>> turns = turns();
        final Set<String> through = new LinkedHashSet<>();
        for (final String way : ways) {
            final Map<String, Gone> best = new TreeMap<>();
            gone(new Gone(List.of(), way, 0, 0), turns, ways, best);
            best.forEach((to, gone) -> {
                if (!expressway(to).equals(expressway(way))) {
                    through.addAll(gone.slips());
                }
            });
        }
        return through;
    }

    /** From a place along a road onto another, at a place along that. */
    private record Turn(double from, String onto, double at) implements Scalar {
    }

    /** A way gone: by which slip roads, to so far along which road, and how far along them all. */
    private record Gone(List<String> slips, String road, double at, double far) implements Scalar {
    }

    /** The best way on from {@code here} to each of {@code ways} put in {@code best}. */
    private void gone(final Gone here, final Map<String, List<Turn>> turns, final Set<String> ways,
                      final Map<String, Gone> best) {
        for (final Turn turn : turns.getOrDefault(here.road(), List.of())) {
            if (turn.from() < here.at()) {
                continue;
            }
            // how far along the expressway it is left is no part of the way
            final double far = here.far() + (here.slips().isEmpty() ? 0 : turn.from() - here.at());
            if (ways.contains(turn.onto())) {
                best.merge(turn.onto(), new Gone(here.slips(), turn.onto(), turn.at(), far), (was, now) ->
                        now.far() < was.far() ? now : was);
            } else if (slip(turn.onto()) && here.slips().size() < MANY && !here.slips().contains(turn.onto())) {
                final List<String> slips = new ArrayList<>(here.slips());
                slips.add(turn.onto());
                gone(new Gone(slips, turn.onto(), turn.at(), far), turns, ways, best);
            }
        }
    }

    /** Where each road is left for another: at a fork where that starts, or at its own end, where it joins that. */
    private Map<String, List<Turn>> turns() {
        final Network network = layout.network();
        final Map<String, List<Turn>> turns = new TreeMap<>();
        for (final Fork fork : network.forks()) {
            final Road branch = network.at(fork.name(), Fork.GATE).orElseThrow();
            if (branch.start().equals(fork.gate())) {
                turns.computeIfAbsent(fork.road(), road -> new ArrayList<>()).add(new Turn(fork.at(), branch.name(),
                        0));
            } else {
                turns.computeIfAbsent(branch.name(), road -> new ArrayList<>()).add(new Turn(layout.lines()
                        .get(branch.name()).road().length(), fork.road(), fork.at()));
            }
        }
        return turns;
    }

    private boolean slip(final String road) {
        return road.startsWith(Entire.SLIP);
    }

    private String expressway(final String way) {
        return way.substring(0, way.lastIndexOf(' '));
    }
}
