package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The tails of slip roads taken off them: what goes on to a street, which is not there, past where the last other road
 * leaves one. It ends there, its lanes the other's. If that is a carriageway, which is many kilometres long and is
 * not to be turned by a hair, it starts where it did of itself, and the slip road comes into it.
 *
 * @param kept   the roads that keep theirs
 * @param layout the roads, where they lie with them
 */
record Tails(Set<String> kept, Layout layout) implements Scalar {

    /** A slip road no longer than this is none. */
    private static final double SHORT = 5_000;
    /** No more of a section than this is nothing of it. */
    private static final double HAIR = 0.001;

    Tails {
        kept = Set.copyOf(kept);
    }

    /** {@code network} without them. */
    Network off(final Network network) {
        final Map<String, Road> roads = new LinkedHashMap<>();
        network.roads().forEach(road -> roads.put(road.name(), road));
        final List<Fork> forks = new ArrayList<>(network.forks());
        for (final Road road : network.roads()) {
            last(network, road).ifPresent(last -> {
                final Road on = network.at(last.name(), Fork.GATE).orElseThrow();
                roads.put(road.name(), ended(cut(road, last.at()), on.name().startsWith(Entire.SLIP) ? road.finish()
                        : last.gate()));
                if (last.at() < SHORT) {
                    // all but nothing is left of it: the other leaves where it did
                    network.forks().stream().filter(fork -> fork.gate().equals(road.start())).findFirst()
                            .ifPresent(from -> {
                        roads.remove(road.name());
                        forks.remove(from);
                        forks.set(forks.indexOf(last), new Fork(last.name(), from.road(), from.at(), from.side(),
                                last.nose()));
                    });
                } else if (!on.name().startsWith(Entire.SLIP)) {
                    roads.put(on.name(), new Road(on.name(), on.asked(), on.governed(), on.headroom(), on.strips(),
                            new End.Placed(layout.lines().get(on.name()).start()), on.finish(), on.sections(),
                            on.crossings(), on.carried()));
                    forks.set(forks.indexOf(last), new Fork(last.name(), on.name(), 0, last.side() == Side.LEFT
                            ? Side.RIGHT : Side.LEFT, last.nose()));
                }
            });
        }
        return new Network(network.governed(), List.copyOf(roads.values()), network.junctions(), forks,
                network.separations(), network.landmarks());
    }

    /** Where {@code road} is last left by another, if it is to end there. */
    private Optional<Fork> last(final Network network, final Road road) {
        if (kept.contains(road.name()) || !road.name().startsWith(Entire.SLIP)
                || !(road.finish() instanceof End.Free)) {
            return Optional.empty();
        }
        // what is last joined, and not left, goes on to a street with whoever came by that
        return network.forks().stream().filter(fork -> fork.road().equals(road.name()))
                .max(Comparator.comparingDouble(Fork::at)).filter(fork -> network.at(fork.name(), Fork.GATE)
                        .orElseThrow().start().equals(fork.gate()));
    }

    private Road ended(final Road road, final End finish) {
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                finish, road.sections(), road.crossings(), road.carried());
    }

    private Road cut(final Road road, final double at) {
        final List<Section> sections = new ArrayList<>();
        double gone = 0;
        for (final Section section : road.sections()) {
            final double length = section.length().or(0.0);
            if (gone < at - HAIR) {
                sections.add(section.then(Math.min(length, at - gone)));
            }
            gone += length;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), sections, road.crossings(), road.carried().stream().filter(stretch ->
                stretch.from() < at).map(stretch -> new Stretch(stretch.from(), Math.min(at, stretch.to()),
                        stretch.carrier())).toList());
    }
}
