package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Movement;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Round;
import melons.innocent.road.standard.Standards;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * A junction laid out: its mouths with the roads that end there, the one edge round its ground, and the ways through.
 * However many roads come to it, it is made the same way: from each mouth to the next, and from each lane coming in to
 * each going out.
 *
 * @param junction it
 * @param openings its mouths, going round with the clock
 * @param edges    the edge of its ground from each mouth to the next
 * @param corners  how far round each of those is to be, in centimetres; nothing, where it is no corner
 */
public record Area(Junction junction, List<Opening> openings, List<Sweep> edges, List<Double> corners)
        implements Scalar {

    /** How far round a way through goes, the widest first; what is wider has the whole of the room there is. */
    private static final List<Double> ROUND = List.of(1e9, 6_000.0, 4_000.0, 3_000.0, 2_000.0, 1_500.0, 1_200.0,
            1_000.0, 800.0, 600.0, 400.0);
    /** How far from a round's outer edge a way goes round it, the nearest first. */
    private static final List<Double> WITHIN = List.of(250.0, 400.0, 550.0, 700.0, 850.0, 1_000.0, 1_150.0, 1_300.0);
    /** How far from the edge of the ground the middle of a way through is, for a car to go by: but at its ends. */
    private static final double CLEAR = 120;
    /** Places on its edge nearer than this are one, in centimetres. */
    private static final double SAME = 0.1;
    /** Two edges that turn from each other by less have no corner between them: the sine of it. */
    private static final double TURNS = StrictMath.sin(Math.toRadians(4));

    public Area {
        openings = List.copyOf(openings);
        edges = List.copyOf(edges);
        corners = List.copyOf(corners);
    }

    /** {@code junction}, on {@code layout}, every road that ends at it laid out. */
    public Area(final Layout layout, final Junction junction) {
        this(junction, new Around(layout, junction));
    }

    private Area(final Junction junction, final Around around) {
        this(junction, around.openings(), around.edges(), around.corners(around.openings()));
    }

    /** What is round a junction. */
    private record Around(Layout layout, Junction junction) {

        List<Opening> openings() {
            final List<Opening> openings = new ArrayList<>();
            for (final Arm arm : junction.arms()) {
                arm.mouths().forEach(mouth -> openings.add(new Opening(junction, arm, mouth, layout.lines().get(layout
                        .network().at(junction.name(), mouth.name()).orElseThrow().name()).road())));
            }
            return openings;
        }

        List<Sweep> edges() {
            final List<Opening> openings = openings();
            final List<Double> corners = corners(openings);
            final List<Sweep> edges = new ArrayList<>();
            for (int k = 0; k < openings.size(); k++) {
                final Opening one = openings.get(k);
                final Opening next = openings.get((k + 1) % openings.size());
                final double corner = corners.get(k) > 0 ? corners.get(k) : Double.POSITIVE_INFINITY;
                final Optional<Rim> rim = junction.round().stated().map(round -> new Rim(new Sweep.Spot(junction.x()
                        + round.x(), junction.z() + round.z()), round.radius()));
                edges.add(rim.flatMap(round -> corner < Double.POSITIVE_INFINITY ? round.edge(one, next, corner)
                        : round.island(one, next, new Sweep.Spot(junction.x(), junction.z()))).orElseGet(() ->
                                new Sweep(one.at(one.right()), one.way().back(),
                                        next.at(next.left()), next.way(), corner)));
            }
            return edges;
        }

        /** There is a corner from one arm to the next, unless they go on from each other or turn the other way. */
        List<Double> corners(final List<Opening> openings) {
            final List<Double> corners = new ArrayList<>();
            for (int k = 0; k < openings.size(); k++) {
                final Opening one = openings.get(k);
                final Opening next = openings.get((k + 1) % openings.size());
                final Arm arm = junction.arm(one.mouth()).orElseThrow();
                corners.add(one.arm().equals(next.arm()) || one.way().back().turned(next.way()) > -TURNS ? 0.0
                        : arm.corner().or(Math.min(round(arm), round(junction.next(arm)))));
            }
            return corners;
        }

        /** How far round the longest vehicle allowed on all the roads of {@code arm} turns. */
        private double round(final Arm arm) {
            final Network network = layout.network();
            final Standards standards = layout.standards();
            return arm.mouths().stream().map(mouth -> network.at(junction.name(), mouth.name()).orElseThrow())
                    .flatMapToDouble((Road road) -> DoubleStream.of(standards.rules(road.asked(), network.over(road))
                            .orElseThrow().room().corner())).min().orElseThrow();
        }
    }

    /** The edge all round its ground, with the clock: place after place, the last not the first again. */
    public Outline outline() {
        final List<Sweep.Spot> round = new ArrayList<>();
        for (int k = 0; k < openings.size(); k++) {
            final Opening opening = openings.get(k);
            final List<Sweep.Spot> edge = edges.get(k).points();
            Stream.concat(Stream.of(opening.at(opening.left())), edge.subList(0, edge.size() - 1).stream()).filter(
                    spot -> round.isEmpty() || spot.from(round.getLast()) > SAME).forEach(round::add);
        }
        return new Outline(round);
    }

    /** Every way through it: those that are stated, or from every lane coming in to every other arm. */
    public List<Passage> passages() {
        final Outline outline = outline();
        final List<Passage> passages = new ArrayList<>();
        for (final Opening from : openings) {
            for (final Opening to : openings) {
                from.lanes().stream().filter(Opening.Lane::in).forEach(lane -> to.lanes().stream().filter(onto ->
                        !onto.in() && through(from, lane, to, onto)).forEach(onto -> passages.add(new Passage(junction
                                .name(), from, lane, to, onto, swept(outline, from, lane, to, onto)))));
            }
        }
        return passages;
    }

    private boolean through(final Opening from, final Opening.Lane lane, final Opening to, final Opening.Lane onto) {
        return junction.movements().stated().map(stated -> stated.contains(new Movement(new Movement.Place(from
                .mouth(), lane.name()), new Movement.Place(to.mouth(), onto.name())))).orElse(!from.arm().equals(to
                        .arm()));
    }

    /** The widest way from the one to the other that keeps clear of the edges; or the one that keeps clearest. */
    private Sweep swept(final Outline outline, final Opening from, final Opening.Lane lane, final Opening to,
                        final Opening.Lane onto) {
        Sweep best = null;
        double clearest = Double.NEGATIVE_INFINITY;
        for (final double round : ROUND) {
            final Sweep sweep = new Sweep(from.at(lane.across()), from.way().back(), to.at(onto.across()), to.way(),
                    round);
            final double clear = outline.clear(sweep, CLEAR);
            if (clear > clearest + 1) {
                clearest = clear;
                best = sweep;
            }
            if (clear >= CLEAR) {
                return sweep;
            }
        }
        for (final double in : junction.round().stated().isPresent() ? WITHIN : List.<Double>of()) {
            final Sweep sweep = rim().within(from.at(lane.across()), from.way().back(), to.at(onto.across()), to.way(),
                    junction.round().stated().orElseThrow().radius() - in);
            final double clear = outline.clear(sweep, CLEAR);
            if (clear > clearest + 1) {
                clearest = clear;
                best = sweep;
            }
        }
        return best;
    }

    private Rim rim() {
        final Round round = junction.round().stated().orElseThrow();
        return new Rim(new Sweep.Spot(junction.x() + round.x(), junction.z() + round.z()), round.radius());
    }
}
