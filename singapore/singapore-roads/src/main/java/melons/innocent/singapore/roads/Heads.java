package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Stretch;

import java.util.ArrayList;
import java.util.List;

/**
 * The heads of carriageways taken off them: what comes before the first road that joins one, which nothing leads onto,
 * where it is so long that it lies over the very roads that come to join it. It starts where the first of them joins.
 *
 * @param layout the roads, where they lie with them
 */
record Heads(Layout layout) implements Scalar {

    /** How long a head is, to be taken off, at least; and at most, what is longer being no head. */
    private static final double LEAST = 10_000;
    private static final double MOST = 20_000;

    /** {@code network} without them. */
    Network off(final Network network) {
        Network off = network;
        for (final Road road : network.roads()) {
            final double first = network.forks().stream().filter(fork -> fork.road().equals(road.name()))
                    .mapToDouble(Fork::at).min().orElse(0);
            if (!road.name().startsWith(Entire.SLIP) && road.start() instanceof End.Placed && first > LEAST
                    && first < MOST) {
                off = off(off, road, first);
            }
        }
        return off;
    }

    private Network off(final Network network, final Road road, final double head) {
        return new Network(network.governed(), network.roads().stream().map(other -> other == road ? cut(road, head)
                : other).toList(), network.junctions(), network.forks().stream().map(fork -> fork.road()
                .equals(road.name()) ? new Fork(fork.name(), fork.road(), fork.at() - head, fork.side(), fork.nose())
                : fork).toList(), network.separations().stream().filter(over -> !over.upper().equals(road.name())
                || over.near().or(head) >= head).map(over -> over.upper().equals(road.name()) && over.near().stated()
                .isPresent() ? new Separation(over.name(), over.upper(), over.lower(), new Given.Stated<>(
                        over.near().or(head) - head), over.bridge()) : over).toList(), network.landmarks());
    }

    private Road cut(final Road road, final double head) {
        final List<Section> sections = new ArrayList<>();
        double gone = 0;
        for (final Section section : road.sections()) {
            final double end = gone + section.length().or(0.0);
            if (end > head) {
                sections.add(section.then(end - Math.max(gone, head)));
            }
            gone = end;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                new End.Placed(layout.lines().get(road.name()).at(head)), road.finish(), sections, road.crossings(),
                road.carried().stream().filter(stretch -> stretch.to() > head).map(stretch -> new Stretch(
                        Math.max(0, stretch.from() - head), stretch.to() - head, stretch.carrier())).toList());
    }
}
