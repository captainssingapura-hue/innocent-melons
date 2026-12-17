package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.Standards;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * What the map leaves wrong with the expressways, settled by hand as a text kept with this module says, one thing to a
 * line: a road that is not there taken out, one begun or ended elsewhere, how many lanes it has somewhere, and which of
 * two that cross is over the other.
 *
 * @param standards what the roads are built to
 */
record Settled(Standards standards) implements StatelessFunctionalObject {

    private static final String KEPT = "settled.txt";
    private static final double METRE = 100;
    /** No more of a section than this is nothing of it. */
    private static final double HAIR = 0.001;

    /** {@code network}, all of it settled. */
    Network in(final Network network) {
        Network settled = network;
        for (final String line : kept()) {
            if (!line.startsWith("#") && !line.isBlank()) {
                settled = in(settled, line.split("\t"));
            }
        }
        return settled;
    }

    private List<String> kept() {
        try (InputStream text = Settled.class.getResourceAsStream(KEPT)) {
            return new String(text.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }

    private Network in(final Network network, final String[] line) {
        return switch (line[0]) {
            case "gone" -> without(network, network.road(line[1]).orElseThrow());
            case "from" -> begun(network, line[1], metres(line[2]));
            case "till" -> with(network, line[1], road -> cut(road, 0, metres(line[2])));
            case "lanes" -> with(network, line[1], road -> laid(road, metres(line[2]), metres(line[3]),
                    Integer.parseInt(line[4])));
            case "over" -> new Network(network.governed(), network.roads(), network.junctions(), network.forks(),
                    Stream.concat(network.separations().stream(), Stream.of(new Separation("settled " + line[1] + " "
                            + line[2], line[1], line[2], new Given.Stated<>(metres(line[3])), new Given.Derived<>())))
                            .toList(), network.landmarks());
            default -> throw new IllegalArgumentException("nothing is settled by " + line[0]);
        };
    }

    private double metres(final String number) {
        return Double.parseDouble(number) * METRE;
    }

    private Network with(final Network network, final String name, final UnaryOperator<Road> settled) {
        network.road(name).orElseThrow();
        return new Network(network.governed(), network.roads().stream().map(road -> road.name().equals(name)
                ? settled.apply(road) : road).toList(), network.junctions(), network.forks(), network.separations(),
                network.landmarks());
    }

    /** Without {@code gone}: what leaves it at its very start leaves what it left, there. */
    private Network without(final Network network, final Road gone) {
        final Fork from = network.forks().stream().filter(fork -> fork.gate().equals(gone.start())).findFirst()
                .orElseThrow();
        return new Network(network.governed(), network.roads().stream().filter(road -> road != gone).toList(),
                network.junctions(), network.forks().stream().filter(fork -> fork != from).map(fork -> !fork.road()
                .equals(gone.name()) ? fork : new Fork(fork.name(), from.road(), from.at(), from.side(), fork.nose()))
                .toList(), network.separations().stream().filter(over -> !over.upper().equals(gone.name())
                && !over.lower().equals(gone.name())).toList(), network.landmarks());
    }

    /** {@code name} begun {@code from} along it, where it lies: what is at a place along it stays there. */
    private Network begun(final Network network, final String name, final double from) {
        final Alignment line = new Layout(network, standards).lines().get(name);
        final Network begun = with(network, name, road -> begun(cut(road, from, line.road().length()), new End.Placed(
                line.at(from))));
        return new Network(begun.governed(), begun.roads(), begun.junctions(), begun.forks().stream().map(fork ->
                fork.road().equals(name) ? new Fork(fork.name(), name, fork.at() - from, fork.side(), fork.nose())
                        : fork).toList(), begun.separations().stream().map(over -> over.upper().equals(name)
                                ? new Separation(over.name(), name, over.lower(), new Given.Stated<>(over.near().or(0.0)
                                        - from), over.bridge()) : over).toList(), begun.landmarks());
    }

    private Road begun(final Road road, final End start) {
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), start,
                road.finish(), road.sections(), road.crossings(), road.carried());
    }

    /** {@code road} only from one place along it to another. */
    private Road cut(final Road road, final double from, final double to) {
        final List<Section> sections = new ArrayList<>();
        double begins = 0;
        for (final Section section : road.sections()) {
            final double ends = begins + section.length().or(0.0);
            if (Math.min(to, ends) - Math.max(from, begins) > HAIR) {
                sections.add(section.then(Math.min(to, ends) - Math.max(from, begins)));
            }
            begins = ends;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), sections, road.crossings(), road.carried().stream().filter(stretch -> stretch.from() < to
                        && stretch.to() > from).map(stretch -> new Stretch(Math.max(from, stretch.from()) - from,
                                Math.min(to, stretch.to()) - from, stretch.carrier())).toList());
    }

    /** {@code road} with so many {@code lanes} from one place along it to another. */
    private Road laid(final Road road, final double from, final double to, final int lanes) {
        final int most = road.strips().count() - 2;
        final List<Section> sections = new ArrayList<>();
        double begins = 0;
        for (final Section section : road.sections()) {
            final double ends = begins + section.length().or(0.0);
            final double first = Math.clamp(from, begins, ends);
            final double last = Math.clamp(to, first, ends);
            final Section narrow = section.across(new Carriageways().laid(lanes, most));
            for (final Section part : List.of(section.then(Math.max(HAIR / 2, first - begins)), narrow.then(
                    Math.max(HAIR / 2, last - first)), section.then(Math.max(HAIR / 2, ends - last)))) {
                if (part.length().or(0.0) > HAIR) {
                    sections.add(part);
                }
            }
            begins = ends;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), road.start(),
                road.finish(), sections, road.crossings(), road.carried());
    }
}
