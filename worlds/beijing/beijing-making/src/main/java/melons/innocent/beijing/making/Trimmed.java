package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Part;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The roads round the ring's roundabouts that are not the ring or an avenue, the slip roads and the side lanes, kept
 * only as far as they are round them: a map may have made one of them into a road that goes on far round the city.
 *
 * @param all the roundabouts
 */
record Trimmed(List<Rounded> all) implements Scalar {

    /** How far apart two stretches of a road round two of them are, at most, to be kept as one. */
    private static final double GAP = 20_000;

    /** {@code network}, which has them in place, those roads in it trimmed. */
    Network network(final Network network, final Standards standards) {
        final Layout layout = new Layout(network, standards);
        final Map<String, double[]> kept = new HashMap<>();
        for (final Rounded rounded : all) {
            final Around around = new Around(rounded);
            around.wanted(network).stream().filter(road -> trimmed(network.road(road).orElseThrow())).forEach(road -> {
                final double[] part = around.near(layout.lines().get(road));
                if (around.some(part)) {
                    kept.merge(road, part, (one, other) -> one[1] + GAP < other[0] || other[1] + GAP < one[0]
                            ? (one[1] - one[0] >= other[1] - other[0] ? one : other) : new double[] {Math.min(one[0],
                                    other[0]), Math.max(one[1], other[1])});
                }
            });
        }
        final List<Road> roads = network.roads().stream().map(road -> kept.containsKey(road.name()) ? cut(road,
                layout.lines().get(road.name()), kept.get(road.name())) : road).toList();
        final List<Fork> forks = network.forks().stream().flatMap(fork -> at(kept, fork.road(), fork.at()).map(s ->
                new Fork(fork.name(), fork.road(), s, fork.side(), fork.nose())).stream()).filter(fork -> roads.stream()
                        .anyMatch(road -> road.start().equals(fork.gate()) || road.finish().equals(fork.gate())))
                .toList();
        final List<Road> loose = roads.stream().map(road -> loose(road, forks, layout)).toList();
        final List<Separation> separations = new ArrayList<>();
        network.separations().forEach(over -> at(kept, over.upper(), over.near().or(0.0)).filter(s -> lower(kept,
                over, layout)).ifPresent(s -> separations.add(new Separation(over.name(), over.upper(), over.lower(),
                        new Given.Stated<>(s), over.bridge()))));
        return new Anchored(layout).network(new Network(network.governed(), loose, network.junctions(), forks,
                separations, network.landmarks()), standards, kept);
    }

    /** Whether a road is to be kept only as far as it is round them: a slip road, or a street that is not an avenue. */
    private boolean trimmed(final Road road) {
        return road.asked() instanceof CommonRoad.Slip || road.asked() instanceof CommonRoad.Lane
                || road.asked() instanceof CommonRoad.Street && all.stream().noneMatch(rounded -> rounded.comes()
                        .stream().anyMatch(come -> come.piece().equals(road.name()) && come.arm().equals("avenue")));
    }

    private Road cut(final Road road, final Alignment line, final double[] part) {
        // as it was said, so that it lies where it did
        final Road some = new Part(line, part[0], part[1]).road();
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(), part[0] <= 0
                ? road.start() : some.start(), part[1] >= line.road().length() ? road.finish() : new End.Free(),
                some.sections(), List.of(), List.of());
    }

    /** {@code road}, its ends at no fork that is gone. */
    private Road loose(final Road road, final List<Fork> forks, final Layout layout) {
        final boolean starts = gone(road.start(), forks);
        final boolean ends = gone(road.finish(), forks);
        return starts || ends ? new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                starts ? new End.Placed(layout.lines().get(road.name()).start()) : road.start(), ends ? new End.Free()
                : road.finish(), road.sections(), road.crossings(), road.carried()) : road;
    }

    private boolean gone(final End end, final List<Fork> forks) {
        return end instanceof End.Gate(final String piece, final String gate) && gate.equals(Fork.GATE)
                && forks.stream().noneMatch(fork -> fork.name().equals(piece));
    }

    /** How far along what is kept of {@code road} what was {@code s} along it is, if it is kept. */
    private Optional<Double> at(final Map<String, double[]> kept, final String road, final double s) {
        final double[] part = kept.get(road);
        return part == null ? Optional.of(s) : s < part[0] || s > part[1] ? Optional.empty() : Optional.of(s
                - part[0]);
    }

    /** Whether the lower road of {@code over} is kept where the upper passes over it. */
    private boolean lower(final Map<String, double[]> kept, final Separation over, final Layout layout) {
        final double[] part = kept.get(over.lower());
        if (part == null) {
            return true;
        }
        final Pose there = layout.lines().get(over.upper()).at(over.near().or(0.0));
        final Alignment line = layout.lines().get(over.lower());
        return Stream.iterate(part[0], s -> s <= part[1], s -> s + 500).anyMatch(s -> Math.hypot(line.at(s).x()
                - there.x(), line.at(s).z() - there.z()) < 3_000);
    }
}
