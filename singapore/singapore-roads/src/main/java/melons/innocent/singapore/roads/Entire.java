package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Some expressways out of a network, all there is of each: both its carriageways, every slip road that leaves or
 * joins them, and every one that leaves or joins one of those, but for the ways through street junctions
 * ({@link Links}); with the carriageways of whatever other expressways those come from and go to, but not the slip
 * roads that are only theirs. A road that started from one left out starts where it did all the same, and one that
 * ended on one ends free.
 *
 * @param called the expressways, as they are called: CTE, PIE
 */
public record Entire(List<String> called) implements StatelessFunctionalObject {

    /** What a slip road's name begins with. */
    private static final String SLIP = "slip ";

    public Entire {
        called = List.copyOf(called);
        if (called.isEmpty()) {
            throw new IllegalArgumentException("no expressway is called for");
        }
    }

    /** Them out of {@code expressways}, which {@code layout} has laid out. */
    public Network of(final Expressways expressways, final Layout layout) {
        final Network whole = layout.network();
        final Set<String> names = names(whole);
        names.removeAll(new Links(expressways, layout).of(names.stream().filter(name -> name.startsWith(SLIP))
                .toList()));
        final List<Fork> forks = whole.forks().stream().filter(fork -> names.contains(fork.road())
                && names.contains(branch(whole, fork))).toList();
        return new Network(whole.governed(), whole.roads().stream().filter(road -> names.contains(road.name()))
                .map(road -> loose(road, layout, forks)).toList(), List.of(), forks, whole.separations().stream()
                .filter(crossing -> names.contains(crossing.upper()) && names.contains(crossing.lower())).toList(),
                List.of());
    }

    private Set<String> names(final Network whole) {
        final Set<String> names = new LinkedHashSet<>();
        for (final String one : called) {
            final List<String> ways = whole.roads().stream().map(Road::name).filter(name -> name.startsWith(one + " "))
                    .toList();
            if (ways.isEmpty() || SLIP.startsWith(one)) {
                throw new IllegalArgumentException("no expressway here is called " + one);
            }
            names.addAll(ways);
        }
        final Deque<String> left = new ArrayDeque<>(names);
        while (!left.isEmpty()) {
            final String road = left.poll();
            for (final Fork fork : whole.forks()) {
                final String branch = branch(whole, fork);
                if (fork.road().equals(road) || branch.equals(road)) {
                    final String other = branch.equals(road) ? fork.road() : branch;
                    // another expressway is taken, but nothing is gone on to from it
                    if (names.add(other) && other.startsWith(SLIP)) {
                        left.add(other);
                    }
                }
            }
        }
        return names;
    }

    /** The road that leaves or joins at {@code fork}. */
    private String branch(final Network whole, final Fork fork) {
        return whole.at(fork.name(), Fork.GATE).map(Road::name).orElseThrow();
    }

    /** {@code road}, where it starts and ends on one left out cut loose from it, as it lies. */
    private Road loose(final Road road, final Layout layout, final List<Fork> forks) {
        final End start = kept(road.start(), forks) ? road.start()
                : new End.Placed(layout.lines().get(road.name()).at(0));
        final End finish = kept(road.finish(), forks) ? road.finish() : new End.Free();
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), start, finish,
                road.sections(), road.crossings(), road.carried());
    }

    private boolean kept(final End end, final List<Fork> forks) {
        return !(end instanceof End.Gate) || forks.stream().anyMatch(fork -> fork.gate().equals(end));
    }
}
