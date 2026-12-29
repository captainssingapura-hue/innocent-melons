package melons.innocent.grounds.roads.finding;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.roads.LaidJunction;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.Surfacing;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Proposed;
import melons.innocent.grounds.works.under.ProposedBox;
import melons.innocent.grounds.works.under.ProposedBridge;
import melons.innocent.grounds.works.under.ProposedFormation;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Requirement;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Proposes the groundworks for every road of a network on a land, to be written down. It goes along the network: what
 * goes on alike is gone along as one, whatever sections it is of, and divided only where something else is to be under
 * it. Each has the land as the roads under it leave it, and keeps its banks and its piers off them.
 *
 * @param map      the roads
 * @param usual    what a section has besides its pavement where nobody says
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 * @param surfaced what a road of a class is surfaced with, where that is not asphalt
 * @param banked   how high over the land they are banked up at most, before a bridge carries them, in metres
 */
public record RoadGroundworks(RoadMap map, Dressing usual, Relief land, double datum,
                              Map<Requirement, Surfacing> surfaced, double banked) {

    /** A round tunnel: how wide from its middle, how high that is, how thick its concrete, and its box's roof. */
    private static final double WIDE = 5;
    private static final double MIDDLE = 2.5;
    private static final double LINING = 0.5;
    private static final double MOUTH = 5.7;
    private static final Sides.Side ANY = new Sides.Side(1, 1);

    public RoadGroundworks {
        surfaced = Map.copyOf(surfaced);
    }

    /** Banked up no higher than any road is. */
    public RoadGroundworks(final RoadMap map, final Dressing usual, final Relief land, final double datum,
                           final Map<Requirement, Surfacing> surfaced) {
        this(map, usual, land, datum, surfaced, Divided.BANKED);
    }

    /** For roads all of asphalt. */
    public RoadGroundworks(final RoadMap map, final Dressing usual, final Relief land, final double datum) {
        this(map, usual, land, datum, Map.of());
    }

    /** All of them, in the order the network is gone along. */
    public List<Supporting> found() {
        final MapWorks works = new MapWorks(map);
        final List<Chain> chains = new Chains(works).all();
        final Others others = new Others(works, tunnels(chains), land, datum);
        final LaidMap laid = new LaidMap(map, List.of(), usual, datum, surfaced);
        return Stream.concat(chains.parallelStream().flatMap(chain -> under(chain, others, laid)
                .stream()), map.sections().parallelStream().map(one -> one.section()).filter(
                        JunctionSection.class::isInstance).map(one -> formed((JunctionSection) one, others))).toList();
    }

    /** What of the roads is so deep in the land that it goes under that, whatever else there is. */
    private List<Part> tunnels(final List<Chain> chains) {
        return chains.parallelStream().flatMap(chain -> new Divided(chain, 0, 0, land, datum, spot -> false, banked)
                .pieces().stream()).filter(
                piece -> piece.under() == Divided.Under.BOX || piece.under() == Divided.Under.ROUND).flatMap(piece ->
                        piece.parts().stream()).toList();
    }

    private Formation formed(final JunctionSection junction, final Others others) {
        final LaidJunction any = new LaidJunction(new Formation("any", junction.name(), ANY, ANY, 1), junction, datum);
        return new ProposedFormation(junction.name(), any.underside(), new Left(land, others.of(List.of(junction
                .name()))).relief(), datum).found();
    }

    private List<Supporting> under(final Chain chain, final Others others, final LaidMap laid) {
        final Others.Of near = others.of(chain.sections().stream().map(Section::name).toList());
        final Relief left = new Left(land, near).relief();
        return new Divided(chain, 0, 0, left, datum, near::at, banked).pieces().stream().map(piece -> under(piece, left,
                near, laid)).toList();
    }

    private Supporting under(final Divided.Piece piece, final Relief left, final Others.Of near, final LaidMap laid) {
        return switch (piece.under()) {
            case BRIDGE -> bridged(piece, left, near, laid);
            case BOX -> new ProposedBox(name(piece, "box tunnel"), piece.parts(), piece.behind(), undersides(piece,
                    laid), left, datum).found();
            case ROUND -> new RoundTunnel(name(piece, "round tunnel"), piece.parts(), WIDE, MIDDLE, LINING, LINING,
                    new RoundTunnel.Mouth(MOUTH, LINING));
            case EARTHWORK -> simpler(new Proposed(name(piece, "earthwork"), piece.parts(), undersides(piece, laid),
                    left, datum, near::at).found());
        };
    }

    private Earthwork simpler(final Earthwork work) {
        return new Earthwork(work.name(), work.supports(), work.surface(), work.left().simpler(), work.right()
                .simpler(), work.deep());
    }

    private Supporting bridged(final Divided.Piece piece, final Relief left, final Others.Of near,
                               final LaidMap laid) {
        return new ProposedBridge(name(piece, "bridge"), piece.parts(), undersides(piece, laid), left, datum, near::at)
                .found();
    }

    /** It is called after where it begins, and where that goes on into another section after where it ends as well. */
    private String name(final Divided.Piece piece, final String what) {
        final Part first = piece.parts().getFirst();
        final Part last = piece.parts().getLast();
        return (first.equals(last) ? first.name() : String.format("%s, %.0f m, to %s, %.0f m", first.of(), first.from(),
                last.of(), last.to())) + ": " + what;
    }

    /** The underside of each part, whatever it is to lie on: nothing is said of that yet. */
    private List<Strip> undersides(final Divided.Piece piece, final LaidMap laid) {
        final Sides any = new Sides(List.of(new Sides.At(0, ANY, ANY)));
        return laid.road(new Earthwork("any", piece.parts(), Optional.empty(), any, any, 1)).undersides();
    }
}
