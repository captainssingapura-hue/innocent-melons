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
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Makes junctions where streets meet that are laid out going on through each other: each street ends at one junction
 * and is another road from there on, lying where it did. What leaves or joins a street within one leaves nothing any
 * more, and begins or ends where it lies.
 */
public final class Crossroads {

    /** A road shorter than this between two junctions is none, and they ought to be one. */
    private static final double SHORT = 1_500;

    /** How far from a junction a street is asked what it is called. */
    private static final double BESIDE = 3_000;
    /** How long a lane is at most that only cuts a corner. */
    private static final double TURNING = 15_000;

    private final Layout layout;
    private final Called called;
    private final Function<Meets.Place, Optional<String>> known;
    private final UnaryOperator<Road> suited;
    private final List<Junction> junctions = new ArrayList<>();
    private final Map<String, List<double[]>> gone = new TreeMap<>();
    private final Map<String, List<Piece>> pieces = new LinkedHashMap<>();
    private final List<String> said = new ArrayList<>();
    private final Map<String, Integer> used = new HashMap<>();

    /** What a street is called that a road is of, so far along it: nothing, if nobody says. */
    @FunctionalInterface
    public interface Called {

        String at(String road, double s);
    }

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
     * At {@code places} on {@code layout}, its streets called as {@code called} says, and those of the places that
     * have a name of their own as they are {@code known}; each piece of a street made as is {@code suited} to it.
     */
    public Crossroads(final Layout layout, final List<Meets.Place> places, final Called called,
                      final Function<Meets.Place, Optional<String>> known, final UnaryOperator<Road> suited) {
        this.layout = layout;
        this.suited = suited;
        this.called = called;
        this.known = known;
        final Parting parting = new Parting(layout);
        for (final Meets.Place place : new Merged(layout, SHORT).places(places)) {
            final Mouthed mouthed = new Mouthed(name(place), place, layout);
            final Junction junction = mouthed.arms() > 1 ? mouthed.junction(called) : null;
            // a street that goes on over an expressway has no corner there
            if (junction != null && (mouthed.arms() > 2 || !parting.through(junction))) {
                junctions.add(junction);
                mouthed.gone(gone);
            }
        }
        layout.network().roads().forEach(road -> pieces.put(road.name(), pieces(road)));
    }

    /** What a place is called, or its two longest streets; and by a number, if another is called so. */
    private String name(final Meets.Place place) {
        final String name = known.apply(place).orElseGet(() -> {
            final String streets = place.spots().entrySet().stream().sorted(Comparator.comparingDouble(
                    (Map.Entry<String, double[]> spot) -> -length(layout.network().road(spot.getKey()).orElseThrow())))
                    .flatMap(spot -> Stream.of(spot.getValue()[0] - BESIDE, spot.getValue()[1] + BESIDE).map(s ->
                            called.at(spot.getKey(), s))).filter(street -> !street.isEmpty()).distinct().limit(2)
                    .collect(Collectors.joining(" x "));
            return streets.isEmpty() ? "unnamed" : streets;
        });
        final long before = junctions.stream().filter(one -> one.name().equals(name) || one.name().startsWith(name
                + " no. ")).count();
        return before == 0 ? name : name + " no. " + (before + 1);
    }

    private List<Piece> pieces(final Road road) {
        final List<double[]> cuts = gone.getOrDefault(road.name(), List.of()).stream().sorted(Comparator
                .comparingDouble((double[] cut) -> cut[0])).toList();
        if (cuts.isEmpty()) {
            // a street that meets none here has its name with the others all the same
            final boolean street = !(road.asked() instanceof CommonRoad.Slip) && !(road.asked()
                    instanceof CommonRoad.Expressway);
            return List.of(new Piece(street ? suited.apply(piece(road, 0, length(road), name(road, length(road) / 2)))
                    : road, road.name(), 0, length(road)));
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
                pieces.add(new Piece(suited.apply(piece(road, one[0], one[1], name(road, (one[0] + one[1]) / 2))),
                        road.name(), one[0], one[1]));
            } else if (one[0] > 0 && one[1] < length(road)) {
                said.add(String.format("%s has %.0f m between two junctions", road.name(), (one[1] - one[0]) / 100));
            }
        }
        return pieces;
    }

    /** What a piece is called: its street, or its road if that has no name; and a number, each its own. */
    private String name(final Road road, final double middle) {
        final String street = called.at(road.name(), middle);
        final String name = street.isEmpty() ? road.name() + " part" : street;
        return name + " " + used.merge(name, 1, Integer::sum);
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
                        || piece.road().finish().equals(fork.gate()))).collect(Collectors.toCollection(ArrayList::new));
        pieces.replaceAll((road, parts) -> parts.stream().filter(part -> !turning(part, forks)).toList());
        forks.removeIf(fork -> pieces().stream().noneMatch(piece -> piece.road().start().equals(fork.gate())
                || piece.road().finish().equals(fork.gate())));
        final List<Road> roads = pieces().stream().map(piece -> loose(piece, forks)).toList();
        final List<Separation> over = was.separations().stream().flatMap(one -> at(one.upper(), one.near().or(0.0))
                .flatMap(upper -> lower(one).map(lower -> new Separation(one.name(), upper.road().name(), lower.road()
                        .name(), new Given.Stated<>(one.near().or(0.0) - upper.from()), one.bridge()))).stream())
                .toList();
        // and those there were already
        return new Redrawing(new Layout(new Network(was.governed(), roads, Stream.concat(was.junctions().stream(),
                junctions.stream()).toList(), forks, over, was.landmarks()),
                layout.standards()), (road, s) -> 0).network();
    }

    /** Whether it is a short lane that only cut a corner of a junction: that has every way through itself. */
    private boolean turning(final Piece piece, final List<Fork> forks) {
        final Road road = piece.road();
        final boolean turning = road.asked() instanceof CommonRoad.Slip && piece.to() - piece.from() < TURNING
                && (lost(road.start(), forks) || lost(road.finish(), forks));
        if (turning) {
            said.add(road.name() + " is gone, the junction turning as it did");
        }
        return turning;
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
