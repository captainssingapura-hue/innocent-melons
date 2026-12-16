package melons.innocent.road.rising;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forking;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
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

    /** How far short of it a crossing may be, in metres, and still be one. */
    private static final double SHORT = 0.1;
    /** How far apart two that were to cross are, at most, to be made level instead, in metres. */
    private static final double WEAVING = 2.5;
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
     */
    public record Raised(Network network, List<String> left) {
        public Raised {
            left = List.copyOf(left);
        }
    }

    /** {@code network} raised. */
    public Raised raised(final Network network) {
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
        final List<String> left = new ArrayList<>();
        final double[] heights = heights(asked, first, left);
        return new Raised(met(new Graded(network, roads, heights, Map.of())), left);
    }

    /** {@code graded} again and again, each road's ends as high as the roads it leaves and joins have come to be. */
    private Network met(final Graded graded) {
        Network network = graded.raised();
        for (int time = 0; time < TIMES; time++) {
            final Layout layout = new Layout(network, standards);
            final Map<End, Double> gates = new HashMap<>();
            network.forks().forEach(fork -> gates.put(fork.gate(), layout.forked(fork).orElseThrow().gate().up()
                    / METRE));
            network = graded.meeting(gates).raised();
        }
        return network;
    }

    private double[] heights(final Asked asked, final int count, final List<String> left) {
        final Map<String, List<Wishes.Wish>> over = new LinkedHashMap<>();
        final Set<Long> together = asked.together(new Wishes(count));
        final Set<Long> crossed = new HashSet<>();
        final Forking forking = asked.forking();
        for (final Separation crossing : asked.layout().network().separations()) {
            final List<Wishes.Wish> room = asked.over(crossing, together, forking);
            if (room.isEmpty()) {
                left.add(crossing.upper() + " over " + crossing.lower());
            } else {
                over.put(crossing.name(), room);
                crossed.addAll(asked.pairs(room));
            }
        }
        final Lying lying = new Lying(asked.roads().values(), asked.middle(), levels);
        final List<Wishes.Wish> touching = new Touching(asked.middle(), asked.roads().values(), crossed, lying)
                .wishes();
        final Set<String> tight = new HashSet<>();
        final List<List<Wishes.Wish>> gone = new ArrayList<>();
        final int[] firsts = asked.roads().values().stream().mapToInt(Sampled::first).toArray();
        double[] heights = new double[count];
        while (true) {
            final Wishes wishes = new Wishes(count);
            lying.wished(wishes);
            asked.together(wishes);
            touching.forEach(wishes::add);
            over.values().forEach(room -> room.forEach(wishes::add));
            heights = new Solver(wishes, firsts).heights(heights);
            final String worst = worst(over, heights);
            if (worst == null) {
                final double[] come = heights;
                final List<Wishes.Wish> level = gone.stream().filter(room -> near(room, come)).flatMap(List::stream)
                        .map(room -> new Wishes.Wish(room.places(), room.times(), 0, room.care(), false)).toList();
                gone.clear();
                if (level.isEmpty()) {
                    return heights;
                }
                touching.addAll(level);
                continue;
            }
            if (tight.add(worst) && levels.tight() < levels.clear()) {
                over.computeIfPresent(worst, (name, room) -> room.stream().map(this::tight).toList());
                continue;
            }
            gone.add(over.remove(worst));
            asked.layout().network().separations().stream().filter(crossing -> crossing.name().equals(worst))
                    .forEach(crossing -> left.add(crossing.upper() + " over " + crossing.lower()));
        }
    }

    /** Whether two roads left to cross come out so near level that they are to be level, and weave into each other. */
    private boolean near(final List<Wishes.Wish> room, final double[] heights) {
        return room.stream().allMatch(wish -> Math.abs(wish.missed(heights) + wish.amount()) < WEAVING);
    }

    private Wishes.Wish tight(final Wishes.Wish room) {
        return new Wishes.Wish(room.places(), room.times(), levels.tight(), room.care(), room.least());
    }

    /** The crossing furthest short of its room, if any is. */
    private String worst(final Map<String, List<Wishes.Wish>> over, final double[] heights) {
        String worst = null;
        double most = SHORT;
        for (final Map.Entry<String, List<Wishes.Wish>> crossing : over.entrySet()) {
            for (final Wishes.Wish room : crossing.getValue()) {
                if (-room.missed(heights) > most) {
                    most = -room.missed(heights);
                    worst = crossing.getKey();
                }
            }
        }
        return worst;
    }
}
