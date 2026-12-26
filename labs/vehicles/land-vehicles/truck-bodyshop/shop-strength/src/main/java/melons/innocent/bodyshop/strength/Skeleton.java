package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.CellHold;
import melons.innocent.bodyshop.spec.CellJoint;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * A safety cell as its bars' middle lines: a node wherever one bends, ends or is joined, and halfway along each long
 * run; both sides of it. The plates in its corners are left out, so it is stronger than this by what they add.
 *
 * @param nodes   where each node is
 * @param members what runs between them
 * @param jointed the nodes that something is joined at
 * @param held    those that it is held up at
 */
record Skeleton(List<Place> nodes, List<Member> members, Set<Integer> jointed, List<Integer> held) {

    /** A run longer than this has a node in its middle. */
    private static final double LONG = 30;
    private static final double NEAR = 1e-6;

    Skeleton(final SafetyCell cell) {
        this(cell, new LinkedHashMap<>());
    }

    /** One with a node too at each of the places {@code also}, on the bar called what is said there. */
    Skeleton(final SafetyCell cell, final Map<Place, String> also) {
        this(new ArrayList<>(), new ArrayList<>(), new HashSet<>(), new ArrayList<>());
        final Map<String, CellBar> bars = new LinkedHashMap<>();
        for (final CellBar bar : cell.bars()) {
            bars.put(side(bar, false), bar);
            if (bar.paired()) {
                bars.put(side(bar, true), mirrored(bar));
            }
        }
        final Map<String, TreeSet<Double>> stops = new LinkedHashMap<>();
        bars.forEach((name, bar) -> stops.put(name, ends(bar)));
        final List<String[]> pairs = new ArrayList<>();
        final List<double[]> where = new ArrayList<>();
        for (final CellJoint j : cell.joints()) {
            for (final boolean left : new boolean[] {false, true}) {
                final String one = named(bars, j.carrier(), left);
                final String other = named(bars, j.carried(), left);
                if (one != null && other != null) {
                    final Place at = left ? j.at().mirrored() : j.at();
                    final double[] met = {nearest(bars.get(one), at), nearest(bars.get(other), at)};
                    stops.get(one).add(met[0]);
                    stops.get(other).add(met[1]);
                    pairs.add(new String[] {one, other});
                    where.add(met);
                }
            }
        }
        also.forEach((place, name) -> stops.get(name).add(nearest(bars.get(name), place)));
        final Map<Place, String> holds = holds(cell, bars);
        holds.forEach((place, name) -> stops.get(name).add(nearest(bars.get(name), place)));
        final Map<String, Map<Double, Integer>> at = new LinkedHashMap<>();
        bars.forEach((name, bar) -> at.put(name, laid(name, bar, stops.get(name), new Walls(bar.section(),
                cell.thick().of(bar.kind())))));
        for (int k = 0; k < pairs.size(); k++) {
            joined(at.get(pairs.get(k)[0]).get(where.get(k)[0]), at.get(pairs.get(k)[1]).get(where.get(k)[1]));
        }
        holds.forEach((place, name) -> held.add(at.get(name).get(nearest(bars.get(name), place))));
    }

    /** The bar it is held by at each place that it is held up at, on both sides. */
    private Map<Place, String> holds(final SafetyCell cell, final Map<String, CellBar> bars) {
        final Map<Place, String> all = new LinkedHashMap<>();
        for (final CellHold hold : cell.held()) {
            all.put(hold.at(), named(bars, hold.bar(), false));
            all.put(hold.at().mirrored(), named(bars, hold.bar(), true));
        }
        return all;
    }

    private void joined(final int one, final int other) {
        jointed.add(one);
        jointed.add(other);
        if (one != other) {
            members.add(new Member("joint", one, other, new Place(0.3, 0.5, 0.8), Optional.empty()));
        }
    }

    /** The node of the bar called {@code name} that is nearest {@code to}. */
    int nearest(final String name, final Place to) {
        return along(name).stream().min(Comparator.comparingDouble(n -> nodes.get(n).minus(to).length()))
                .orElseThrow();
    }

    /** The nodes of the bar called {@code name}, from end to end. */
    List<Integer> along(final String name) {
        final List<Integer> all = new ArrayList<>();
        for (final Member m : members) {
            if (m.of().equals(name)) {
                if (all.isEmpty()) {
                    all.add(m.a());
                }
                all.add(m.b());
            }
        }
        return all;
    }

    /** The members of a bar, and the number of the node at each of its stops, by how far along it that is. */
    private Map<Double, Integer> laid(final String name, final CellBar bar, final TreeSet<Double> stops,
                                      final Walls walls) {
        final Map<Double, Integer> numbers = new LinkedHashMap<>();
        double before = Double.NaN;
        int last = -1;
        for (final double stop : stops) {
            if (last >= 0 && stop - before < NEAR) {
                numbers.put(stop, last);
                continue;
            }
            if (last >= 0 && stop - before > LONG) {
                last = run(name, bar, last, (before + stop) / 2, walls);
            }
            last = last < 0 ? node(on(bar, stop)) : run(name, bar, last, stop, walls);
            numbers.put(stop, last);
            before = stop;
        }
        return numbers;
    }

    private int run(final String name, final CellBar bar, final int from, final double stop, final Walls walls) {
        final int to = node(on(bar, stop));
        members.add(new Member(name, from, to, bar.facing(), Optional.of(walls)));
        return to;
    }

    /** The number of the node at {@code at}: one that is there already, where two middle lines meet. */
    private int node(final Place at) {
        for (int k = 0; k < nodes.size(); k++) {
            if (nodes.get(k).minus(at).length() < NEAR) {
                return k;
            }
        }
        nodes.add(at);
        return nodes.size() - 1;
    }

    private TreeSet<Double> ends(final CellBar bar) {
        final TreeSet<Double> all = new TreeSet<>(List.of(0.0));
        double along = 0;
        for (int k = 1; k < bar.line().size(); k++) {
            along += bar.line().get(k).minus(bar.line().get(k - 1)).length();
            all.add(along);
        }
        return all;
    }

    private Place on(final CellBar bar, final double stop) {
        double left = stop;
        for (int k = 1; k < bar.line().size(); k++) {
            final Place run = bar.line().get(k).minus(bar.line().get(k - 1));
            if (left <= run.length() + NEAR || k == bar.line().size() - 1) {
                return bar.line().get(k - 1).plus(run.unit().times(left));
            }
            left -= run.length();
        }
        throw new IllegalArgumentException(bar.name() + " has nothing at " + stop);
    }

    /** How far along {@code bar} it comes nearest {@code to}. */
    private double nearest(final CellBar bar, final Place to) {
        double best = 0;
        double least = Double.MAX_VALUE;
        double before = 0;
        for (int k = 1; k < bar.line().size(); k++) {
            final Place from = bar.line().get(k - 1);
            final Place run = bar.line().get(k).minus(from);
            final double share = Math.clamp(to.minus(from).dot(run.unit()), 0, run.length());
            final double off = to.minus(from.plus(run.unit().times(share))).length();
            if (off < least) {
                least = off;
                best = before + share;
            }
            before += run.length();
        }
        return best;
    }

    private String side(final CellBar bar, final boolean left) {
        return (bar.paired() ? left ? "left " : "right " : "") + bar.name();
    }

    /** What the bar {@code name} is called on that side; none if it is no bar. */
    private String named(final Map<String, CellBar> bars, final String name, final boolean left) {
        final String sided = (left ? "left " : "right ") + name;
        return bars.containsKey(sided) ? sided : bars.containsKey(name) ? name : null;
    }

    private CellBar mirrored(final CellBar bar) {
        return new CellBar(bar.name(), bar.kind(), true, bar.line().stream().map(Place::mirrored).toList(),
                bar.section(), bar.facing(), bar.first(), bar.last());
    }
}
