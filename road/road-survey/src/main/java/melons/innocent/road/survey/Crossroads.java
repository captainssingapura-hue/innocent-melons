package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Stretch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Makes junctions where streets meet that are laid out going on through each other: each street ends at one junction
 * and is another road from there on, lying where it did. What leaves or joins a street within one leaves nothing any
 * more, and begins or ends where it lies.
 */
public final class Crossroads {

    /** A road shorter than this between two junctions is none, and they ought to be one. */
    private static final double SHORT = 1_000;

    private final Layout layout;
    private final Function<String, String> called;
    private final Function<Meets.Place, Optional<String>> known;
    private final List<Junction> junctions = new ArrayList<>();
    private final Map<String, List<double[]>> gone = new TreeMap<>();
    private final Map<String, List<Piece>> pieces = new LinkedHashMap<>();
    private final List<String> said = new ArrayList<>();

    /**
     * What is left of a road from one junction to the next.
     *
     * @param road it
     * @param was  the road it is of, by name
     * @param from from where along that
     * @param to   to where
     */
    public record Piece(Road road, String was, double from, double to) {
    }

    /**
     * At {@code places} on {@code layout}, its streets called as {@code called} says by their roads' names, and those
     * of the places that have a name of their own as they are {@code known}.
     */
    public Crossroads(final Layout layout, final List<Meets.Place> places, final Function<String, String> called,
                      final Function<Meets.Place, Optional<String>> known) {
        this.layout = layout;
        this.called = called;
        this.known = known;
        for (final Meets.Place place : places) {
            final Mouthed mouthed = new Mouthed(name(place), place, layout);
            if (mouthed.arms() > 1) {
                junctions.add(mouthed.junction(called));
                mouthed.gone(gone);
            }
        }
        layout.network().roads().forEach(road -> pieces.put(road.name(), pieces(road)));
        pieces.replaceAll((road, parts) -> parts.stream().map(this::alike).toList());
    }

    /** What a place is called, or the streets that meet there, each once; and by a number, if another is so. */
    private String name(final Meets.Place place) {
        final String name = known.apply(place).orElseGet(() -> place.spots().keySet().stream().map(called).filter(
                street -> !street.isEmpty()).distinct().collect(Collectors.joining(" x ")));
        final long before = junctions.stream().filter(one -> one.name().equals(name) || one.name().startsWith(name
                + " no. ")).count();
        return before == 0 ? name : name + " no. " + (before + 1);
    }

    private List<Piece> pieces(final Road road) {
        final List<double[]> cuts = gone.getOrDefault(road.name(), List.of()).stream().sorted(Comparator
                .comparingDouble((double[] cut) -> cut[0])).toList();
        if (cuts.isEmpty()) {
            return List.of(new Piece(road, road.name(), 0, length(road)));
        }
        final List<double[]> left = new ArrayList<>();
        double from = 0;
        for (final double[] cut : cuts) {
            left.add(new double[] {from, cut[0]});
            from = Math.max(from, cut[1]);
        }
        left.add(new double[] {from, length(road)});
        final List<Piece> pieces = new ArrayList<>();
        for (final double[] one : left) {
            if (one[1] - one[0] > SHORT) {
                pieces.add(new Piece(piece(road, one[0], one[1], left.size() == 1 ? road.name() : road.name() + "-"
                        + (pieces.size() + 1)), road.name(), one[0], one[1]));
            } else if (one[0] > 0 && one[1] < length(road)) {
                said.add(String.format("%s has %.0f m between two junctions", road.name(), (one[1] - one[0]) / 100));
            }
        }
        return pieces;
    }

    private Road piece(final Road road, final double from, final double to, final String name) {
        final Alignment line = layout.lines().get(road.name());
        final Road part = new Part(line, from, to).road();
        return new Road(name, road.asked(), road.governed(), road.headroom(), road.strips(), from == 0
                ? road.start() : gate(line, from, road.name() + " out"), to == length(road) ? road.finish()
                : gate(line, to, road.name() + " in"), part.sections(), List.of(), road.carried().stream()
                .filter(one -> one.to() > from && one.from() < to).map(one -> new Stretch(Math.max(0, one.from()
                        - from), Math.min(to, one.to()) - from, one.carrier())).toList());
    }

    /**
     * {@code piece} called as what goes the other way between the same two junctions, if the one road goes on through
     * more of them than the other: a street that changes its name is known by it on the side that begins or ends there.
     */
    private Piece alike(final Piece piece) {
        final Road road = piece.road();
        final String own = called.apply(piece.was());
        return pieces().stream().filter(other -> !called.apply(other.was()).equals(own) && between(road, other.road())
                && pieces.get(other.was()).size() < pieces.get(piece.was()).size()).findFirst().map(other ->
                new Piece(new Road(called.apply(other.was()) + " " + road.name().substring(own.length() + 1) + " back",
                        road.asked(), road.governed(), road.headroom(), road.strips(), road.start(), road.finish(),
                        road.sections(), road.crossings(), road.carried()), piece.was(), piece.from(), piece.to()))
                .orElse(piece);
    }

    /** Whether the one goes from a junction to another, and the other back from that to it. */
    private boolean between(final Road road, final Road other) {
        return piece(road.start()).isPresent() && piece(road.finish()).isPresent()
                && piece(road.start()).equals(piece(other.finish())) && piece(road.finish()).equals(piece(other
                        .start()));
    }

    /** The junction an end is at, if it is at one. */
    private Optional<String> piece(final End end) {
        return end instanceof End.Gate(final String junction, final String mouth) && !mouth.equals(Fork.GATE)
                ? Optional.of(junction) : Optional.empty();
    }

    /** The mouth called so that is there. */
    private End gate(final Alignment line, final double s, final String mouth) {
        final Junction there = junctions.stream().filter(one -> one.mouth(mouth).isPresent()).min(Comparator
                .comparingDouble(one -> off(line, s, one, one.mouth(mouth).orElseThrow()))).orElseThrow();
        return there.gate(there.mouth(mouth).orElseThrow());
    }

    private double off(final Alignment line, final double s, final Junction junction, final Mouth mouth) {
        return StrictMath.hypot(line.at(s).x() - junction.pose(mouth).x(), line.at(s).z() - junction.pose(mouth).z());
    }

    private double length(final Road road) {
        return layout.lines().get(road.name()).road().length();
    }

    /** What is left of every road. */
    public List<Piece> pieces() {
        return pieces.values().stream().flatMap(List::stream).toList();
    }

    /** What did not come out as it is to. */
    public List<String> said() {
        return List.copyOf(said);
    }

    /** The roads that end at the junctions, and the rest as they were; each brought exactly to its mouths. */
    public Network network() {
        final Network was = layout.network();
        final List<Fork> forks = was.forks().stream().flatMap(fork -> at(fork.road(), fork.at()).map(piece ->
                new Fork(fork.name(), piece.road().name(), fork.at() - piece.from(), fork.side(), fork.nose()))
                .stream())
                .filter(fork -> pieces().stream().anyMatch(piece -> piece.road().start().equals(fork.gate())
                        || piece.road().finish().equals(fork.gate()))).toList();
        final List<Road> roads = pieces().stream().map(piece -> loose(piece, forks)).toList();
        final List<Separation> over = was.separations().stream().flatMap(one -> at(one.upper(), one.near().or(0.0))
                .flatMap(upper -> lower(one).map(lower -> new Separation(one.name(), upper.road().name(), lower.road()
                        .name(), new Given.Stated<>(one.near().or(0.0) - upper.from()), one.bridge()))).stream())
                .toList();
        return new Redrawing(new Layout(new Network(was.governed(), roads, junctions, forks, over, was.landmarks()),
                layout.standards()), (road, s) -> 0).network();
    }

    /** {@code piece}, its ends free that were at forks which are gone. */
    private Road loose(final Piece piece, final List<Fork> forks) {
        final Road road = piece.road();
        final boolean starts = lost(road.start(), forks);
        final boolean ends = lost(road.finish(), forks);
        if (starts || ends) {
            said.add(road.name() + (starts ? " leaves" : " joins") + " nothing any more");
        }
        return starts || ends ? new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                starts ? new End.Placed(layout.lines().get(piece.was()).at(piece.from())) : road.start(), ends
                ? new End.Free() : road.finish(), road.sections(), road.crossings(), road.carried()) : road;
    }

    private boolean lost(final End end, final List<Fork> forks) {
        return end instanceof End.Gate(final String piece, final String gate) && gate.equals(Fork.GATE)
                && forks.stream().noneMatch(fork -> fork.name().equals(piece));
    }

    private Optional<Piece> at(final String road, final double s) {
        return pieces.get(road).stream().filter(piece -> s >= piece.from() && s <= piece.to()).findFirst();
    }

    /** The piece of the lower road that is nearest to where the upper one passes over it. */
    private Optional<Piece> lower(final Separation over) {
        final Pose there = layout.lines().get(over.upper()).at(over.near().or(0.0));
        return pieces.get(over.lower()).stream().min(Comparator.comparingDouble(piece -> {
            final Alignment line = layout.lines().get(over.lower());
            double near = Double.POSITIVE_INFINITY;
            for (double s = piece.from(); s <= piece.to(); s += SHORT) {
                near = Math.min(near, StrictMath.hypot(line.at(s).x() - there.x(), line.at(s).z() - there.z()));
            }
            return near;
        }));
    }
}
