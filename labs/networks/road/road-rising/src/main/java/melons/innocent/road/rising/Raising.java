package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Raises a network's roads, which lie level, as high as roads lie, and where one passes over another; and sinks them
 * where they are in tunnels. Where a crossing has no room for all that is wished, it has less. One that cannot be, its
 * upper road being at once the same height as the lower, is left out, the one furthest from it first, and said; and so
 * is one whose roads nowhere lie over each other where it says they do.
 *
 * @param standards what the roads are built to
 * @param levels    how high they are to lie
 */
public record Raising(Standards standards, Levels levels) implements StatelessFunctionalObject {

    private static final double METRE = 100;
    /** How often roads are made to meet: each time those hung from one another meet a little nearer. */
    private static final int TIMES = 4;

    /** Raises roads that lie on the ground by {@code clear} metres over one another. */
    public Raising(final Standards standards, final double clear) {
        this(standards, new Levels(clear));
    }

    /**
     * A network raised.
     *
     * @param network its specification, its sections rising and falling
     * @param left    each crossing left out, level
     * @param unmet   each road that could not come to an elevation said of it, or only by being too steep
     */
    public record Raised(Network network, List<String> left, List<String> unmet) {
        public Raised {
            left = List.copyOf(left);
            unmet = List.copyOf(unmet);
        }
    }

    /** {@code network} raised. */
    public Raised raised(final Network network) {
        return raised(network, Set.of(), new Stated());
    }

    /**
     * The same, some elevations {@code stated}; and which of the two roads is over only {@code guessed} at some
     * crossings, by their names.
     */
    public Raised raised(final Network network, final Set<String> guessed, final Stated stated) {
        final Layout layout = new Layout(network, standards);
        final Map<String, Sampled> roads = new LinkedHashMap<>();
        int first = 0;
        for (final Road road : network.roads()) {
            final Alignment line = layout.lines().get(road.name());
            final Sampled sampled = new Sampled(line, standards.rules(road.asked(), network.over(road)).orElseThrow(),
                    first);
            roads.put(road.name(), sampled);
            first += sampled.count();
        }
        final Asked asked = new Asked(layout, roads, levels.clear());
        final Set<Long> together = asked.together(new Wishes(first));
        final Crossings crossings = new Crossings(asked, together, levels, guessed);
        final Map<Integer, Double> said = stated.places(network, roads.values());
        final double[] heights = heights(asked, together, crossings, new Lying(roads.values(), asked.middle(), levels,
                said, junctions(network)), first);
        return new Raised(met(new Graded(crossings.said(network), roads, heights, Map.of())), crossings.left(),
                stated.unmet(roads.values(), said, heights));
    }

    /** How high each mouth of a junction is, in metres. */
    private Map<End, Double> junctions(final Network network) {
        final Map<End, Double> gates = new HashMap<>();
        network.junctions().forEach(junction -> junction.mouths().forEach(mouth -> gates.put(junction.gate(mouth),
                junction.up() / METRE)));
        return gates;
    }

    /** {@code graded} again and again, each road's ends as high as the roads it leaves and joins have come to be. */
    private Network met(final Graded graded) {
        Network network = graded.raised();
        for (int time = 0; time < TIMES; time++) {
            final Layout layout = new Layout(network, standards);
            final Map<End, Double> gates = new HashMap<>(junctions(network));
            network.forks().forEach(fork -> gates.put(fork.gate(), layout.forked(fork).orElseThrow().gate().up()
                    / METRE));
            network = graded.meeting(gates).raised();
        }
        return network;
    }

    /** The heights, {@code crossings} given up little by little until those left have their room. */
    private double[] heights(final Asked asked, final Set<Long> together, final Crossings crossings, final Lying lying,
                             final int count) {
        final List<Wishes.Wish> touching = new Touching(asked.middle(), asked.roads().values(), crossings.crossed(),
                lying).wishes();
        final int[] firsts = asked.roads().values().stream().mapToInt(Sampled::first).toArray();
        double[] heights = new double[count];
        while (true) {
            final Wishes wishes = new Wishes(count);
            lying.wished(wishes, beside(together, touching));
            asked.together(wishes);
            touching.forEach(wishes::add);
            crossings.wishes().forEach(wishes::add);
            heights = new Solver(wishes, firsts).heights(heights);
            if (!crossings.yielded(heights)) {
                final List<Wishes.Wish> level = crossings.weaving(heights);
                if (level.isEmpty()) {
                    return heights;
                }
                touching.addAll(level);
            }
        }
    }

    /** The places that run {@code together} with another road's, or touch one. */
    private Set<Integer> beside(final Set<Long> together, final List<Wishes.Wish> touching) {
        final Set<Integer> beside = new HashSet<>();
        together.forEach(pair -> {
            beside.add((int) (pair >> 32));
            beside.add((int) (long) pair);
        });
        touching.forEach(wish -> Arrays.stream(wish.places()).forEach(beside::add));
        return beside;
    }
}
