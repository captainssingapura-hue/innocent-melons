package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * How high a stack's flyovers are, said in its spec, from what each place it passes over another asks: as high as
 * that one is there and {@link Levels#CLEAR} over it, across the width of it. The lowest flyovers first, over what is
 * already said, and the next over those. Between the places asked, a flyover is said to be as high as the nearest of
 * them asks, less as far from it as {@link #GENTLY} lets it go down: so it rises and falls no more steeply than that
 * between them, and is high enough at each.
 *
 * @param standards what its roads are built to
 * @param levels    which level each flyover is on, by its name: 2 the lowest
 */
record Flyovers(Standards standards, Map<String, Integer> levels) implements Scalar {

    /** How far either side of where it crosses one a flyover is as high as that asks, in centimetres. */
    private static final double ACROSS = 4_000;
    /** How steeply a flyover goes up and down between the places it passes over others, at most. */
    private static final double GENTLY = 0.05;

    Flyovers {
        levels = Map.copyOf(levels);
    }

    /** {@code network}, how high its flyovers are said, level by level from the lowest. */
    Network raised(final Network network) {
        Network raised = network;
        for (final int level : levels.values().stream().distinct().sorted().toList()) {
            raised = raised(raised, levels.entrySet().stream().filter(one -> one.getValue() == level)
                    .map(Map.Entry::getKey).collect(Collectors.toSet()));
        }
        return raised;
    }

    /** {@code network}, how high {@code flyovers} are said, over whatever is under them as it is laid out now. */
    private Network raised(final Network network, final Set<String> flyovers) {
        final Layout layout = new Layout(network, standards);
        final Crossings crossings = new Crossings(layout);
        final Map<String, TreeMap<Double, Double>> asked = new LinkedHashMap<>();
        for (final Separation over : network.separations()) {
            if (flyovers.contains(over.upper())) {
                final double[] at = crossings.at(over);
                final double high = layout.lines().get(over.lower()).at(at[1]).up() + Levels.CLEAR;
                final TreeMap<Double, Double> own = asked.computeIfAbsent(over.upper(), road -> new TreeMap<>());
                for (final double side : new double[] {-ACROSS, ACROSS}) {
                    own.merge(at[0] + side, high, Math::max);
                }
            }
        }
        final List<Road> roads = network.roads().stream().map(road -> asked.containsKey(road.name()) ? new Heights()
                .on(road, ended(network, layout, road, gentle(asked.get(road.name()), layout.lines().get(road.name())
                        .road().length()))) : road).toList();
        return new Network(network.governed(), roads, network.junctions(), network.forks(), network.separations(),
                network.landmarks());
    }

    /**
     * {@code heights}, and how high {@code road} is where it ends besides: as high as the way it joins is there, as it
     * is laid out on {@code layout}, so that it is said, whichever of the two is laid out first.
     */
    private TreeMap<Double, Double> ended(final Network network, final Layout layout, final Road road,
                                          final TreeMap<Double, Double> heights) {
        if (road.finish() instanceof End.Gate(final String piece, final String gate)) {
            network.fork(piece).ifPresent(fork -> heights.put(layout.lines().get(road.name()).road().length(), layout
                    .lines().get(fork.road()).at(fork.at()).up()));
        }
        return heights;
    }

    /**
     * At each place {@code asked}, as high as the highest any place asks less as far from it as {@link #GENTLY} lets
     * it go down; none past either end of the road, {@code length} long.
     */
    private TreeMap<Double, Double> gentle(final TreeMap<Double, Double> asked, final double length) {
        final TreeMap<Double, Double> gentle = new TreeMap<>();
        for (final double at : asked.keySet()) {
            if (at > 0 && at < length) {
                gentle.put(at, asked.entrySet().stream().mapToDouble(one -> one.getValue() - GENTLY * Math.abs(one
                        .getKey() - at)).max().orElseThrow());
            }
        }
        return gentle;
    }
}
