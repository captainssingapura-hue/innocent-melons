package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Knits some roads of a layout together into a network of their own: some of them made one that only go on from each
 * other; some kept in part; and where one comes out on another, or begins from it, and no fork says so, one that does.
 * Forks and crossings there were stay where they were, whichever road they are on now. Roads lie where they did, but
 * for their ends, which come exactly to what they are at.
 */
public final class Knitting {

    /** How far back from where it joins another it is seen on which side of that a road comes. */
    private static final double BACK = 4_000;

    private final Layout layout;
    private final Map<String, Road> roads = new LinkedHashMap<>();
    /** Which road now each of the layout's is of. */
    private final Map<String, String> of = new HashMap<>();
    /** Which roads are to come out on which others, and to begin from which, in the order they are said. */
    private final Map<String, String> joins = new LinkedHashMap<>();
    private final Map<String, String> leaves = new LinkedHashMap<>();
    private final Map<String, Double> further = new HashMap<>();
    private final Set<String> tied = new LinkedHashSet<>();
    private final List<Separation> over = new ArrayList<>();
    private final Map<String, Alignment> rough = new HashMap<>();
    private final List<String> said = new ArrayList<>();
    private final Ties ties;

    public Knitting(final Layout layout) {
        this.layout = layout;
        this.ties = new Ties(layout, of, joins, leaves, rough);
    }

    /** {@code road} as it is, from its one end to its other. */
    public Knitting with(final String road) {
        return with(road, 0, Double.POSITIVE_INFINITY);
    }

    /** {@code road}, but only {@code from} so far along it {@code to} there. */
    public Knitting with(final String road, final double from, final double to) {
        final Alignment line = layout.lines().get(road);
        final Road was = layout.network().road(road).orElseThrow();
        final boolean whole = from <= 0 && to >= line.road().length();
        final Road part = whole ? was : new Part(line, from, Math.min(to, line.road().length())).road();
        added(road, road, was, line.at(from), from <= 0 ? was.start() : new End.Free(), to >= line.road().length()
                ? was.finish() : new End.Free(), part.sections());
        return this;
    }

    /** {@code road}, but only {@code from} so far along it {@code to} there, as a road of its own called so. */
    public Knitting with(final String road, final double from, final double to, final String called) {
        final Alignment line = layout.lines().get(road);
        final Road was = layout.network().road(road).orElseThrow();
        final Road part = new Part(line, from, Math.min(to, line.road().length())).road();
        added(road, called, was, line.at(from), from <= 0 ? was.start() : new End.Free(), to >= line.road().length()
                ? was.finish() : new End.Free(), part.sections());
        return this;
    }

    /** Whether {@code road} is among them already. */
    public boolean has(final String road) {
        return of.containsKey(road);
    }

    /** A road of the same class that no layout has. */
    public Knitting with(final Road road) {
        roads.put(road.name(), road);
        of.put(road.name(), road.name());
        return this;
    }

    /** {@code parts} made one road, called so and as wide as the first: each as far as where the next begins. */
    public Knitting chained(final String name, final List<String> parts) {
        final List<Section> sections = new ArrayList<>();
        for (int k = 0; k < parts.size(); k++) {
            final Alignment line = layout.lines().get(parts.get(k));
            final double to = k == parts.size() - 1 ? line.road().length() : ties.nearest(line, layout.lines().get(parts
                    .get(k + 1)).at(0));
            sections.addAll(new Part(line, 0, to).road().sections());
            of.put(parts.get(k), name);
        }
        final Road first = layout.network().road(parts.getFirst()).orElseThrow();
        added(name, name, first, layout.lines().get(parts.getFirst()).at(0), first.start(), layout.network().road(parts
                .getLast()).orElseThrow().finish(), sections);
        return this;
    }

    private void added(final String name, final String called, final Road was, final Pose at, final End start,
                       final End finish, final List<Section> sections) {
        of.put(name, called);
        roads.put(called, new Road(called, was.asked(), was.governed(), was.headroom(), was.strips(), mouth(start)
                ? start : new End.Placed(at), mouth(finish) || finish instanceof End.Round ? finish : new End.Free(),
                sections, List.of(), List.of()));
    }

    private boolean mouth(final End end) {
        return end instanceof End.Gate(final String piece, final String gate) && layout.network().junction(piece)
                .isPresent();
    }

    /** {@code road} comes out on {@code onto}. */
    public Knitting joining(final String road, final String onto) {
        joins.put(road, onto);
        tied.add(road);
        return this;
    }

    /** {@code road} begins from {@code off}. */
    public Knitting leaving(final String road, final String off) {
        leaves.put(road, off);
        tied.add(road);
        return this;
    }

    /** {@code road} begins from {@code off} just so much further {@code on} along that than it seems to. */
    public Knitting leaving(final String road, final String off, final double on) {
        leaves.put(road, off);
        further.put(road, on);
        tied.add(road);
        return this;
    }

    /** Them all, knitted. */
    public Network network() {
        final Network was = layout.network();
        roads.forEach((name, road) -> rough.put(name, new Alignment(worked(road), start(road))));
        final List<Fork> forks = new ArrayList<>();
        for (final Fork fork : was.forks()) {
            final Optional<Road> branch = was.at(fork.name(), Fork.GATE);
            if (of.containsKey(fork.road()) && branch.isPresent() && of.containsKey(branch.get().name())
                    && !of.get(fork.road()).equals(of.get(branch.get().name()))) {
                final boolean starts = fork.gate().equals(branch.get().start());
                if ((starts ? leaves : joins).containsKey(of.get(branch.get().name()))) {
                    continue;
                }
                forks.add(forked(fork.name(), of.get(branch.get().name()), of.get(fork.road()), starts, layout
                        .lines().get(fork.road()).at(fork.at()), fork.side()));
            }
        }
        tied.forEach(road -> forks.addAll(traced(road)));
        was.separations().stream().filter(one -> of.containsKey(one.upper()) && of.containsKey(one.lower())).forEach(
                one -> ties.still(one).ifPresent(over::add));
        tied.forEach(road -> over.addAll(ties.along(road, over)));
        final List<Junction> junctions = was.junctions().stream().filter(junction -> junction.mouths().stream()
                .allMatch(mouth -> roads.values().stream().anyMatch(road -> junction.gate(mouth).equals(road.start())
                        || junction.gate(mouth).equals(road.finish())))).toList();
        return new Redrawing(new Layout(new Network(was.governed(), List.copyOf(roads.values()), junctions, forks, over,
                List.of()), layout.standards()), (road, s) -> 0).network();
    }

    private Pose start(final Road road) {
        return road.start() instanceof End.Placed(final Pose at) ? at : road.start() instanceof End.Gate(
                final String piece, final String gate) ? layout.network().junction(piece).map(junction -> junction.pose(
                        junction.mouth(gate).orElseThrow())).orElseThrow() : new Pose(0, 0, 0, 0);
    }

    /** {@code branch}, which begins from {@code road} or comes out on it, as it did, at {@code there} on that. */
    private Fork forked(final String name, final String branch, final String road, final boolean starts,
                        final Pose there, final Side side) {
        final Fork fork = new Fork(name, road, ties.nearest(rough.get(road), there), side);
        final Road was = roads.get(branch);
        roads.put(branch, new Road(branch, was.asked(), was.governed(), was.headroom(), was.strips(), starts
                ? fork.gate() : was.start(), starts ? was.finish() : fork.gate(), was.sections(), was.crossings(),
                was.carried()));
        return fork;
    }

    /** {@code branch} traced again to come to the roads it is tied to: at which forks. */
    private List<Fork> traced(final String branch) {
        final Retracing.Found found = new Retracing(roads.get(branch), rough.get(branch)).found(Optional.ofNullable(
                leaves.get(branch)).map(off -> tie(branch, off, true)), Optional.ofNullable(joins.get(branch)).map(
                        onto -> tie(branch, onto, false)));
        roads.put(branch, found.road());
        said.add(String.format(Locale.ROOT, "%s traced again, %.1f m from where it ran at most, at %s", branch,
                found.worst() / 100, found.road().asked()));
        final Pose from = found.forks().stream().filter(fork -> fork.gate().equals(found.road().start())).findFirst()
                .map(fork -> new Forked(fork, rough.get(fork.road()), worked(found.road())).gate()).orElse(rough.get(
                        branch).at(0));
        rough.put(branch, new Alignment(worked(found.road()), from));
        return found.forks();
    }

    private Retracing.Tie tie(final String branch, final String road, final boolean starts) {
        final Alignment line = rough.get(branch);
        final Alignment other = rough.get(road);
        final double back = Math.min(BACK, line.road().length() / 2);
        final double seems = ties.nearest(other, starts ? line.at(0) : line.end());
        final double at = seems + (starts ? further.getOrDefault(branch, 0.0) : 0);
        final Pose out = line.at(starts ? back : line.road().length() - back);
        return new Retracing.Tie(new Fork(branch + (starts ? " off " : " onto ") + road, road, at, ties.side(other.at(
                at), out)), other, starts && further.containsKey(branch));
    }

    private Worked worked(final Road road) {
        return new Worked(road, layout.standards().rules(road.asked(), layout.network().over(road)).orElseThrow());
    }

    /** How near to where they ran those came that were traced again. */
    public List<String> said() {
        return List.copyOf(said);
    }
}
