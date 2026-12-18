package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.rising.FlatLand;
import melons.innocent.road.rising.Levels;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.rising.Stated;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Crossroads;
import melons.innocent.road.survey.Knitting;
import melons.innocent.road.survey.Loose;
import melons.innocent.road.survey.Redrawing;
import melons.innocent.road.survey.Spacing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Makes the specification of the 2nd Ring and the old city's avenues that is kept and built from, and writes it: the
 * ring, every avenue with its junctions, over the ring or under it where it crosses that, and at Fuxingmen and
 * Jianguomen the slip roads from either way of the ring onto Chang'an Avenue into the city, and from that onto either.
 * The streets that run beside the ring are not in it yet: where they meet the avenues the ring is under them.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Joined
 *     -Dexec.args="ring-and-avenues.txt"</pre>
 */
public final class Joined {

    /** How much higher a road passing over another is, in metres: a deck, and headroom for a lorry under it. */
    private static final double CLEAR = 6.6;
    /** How high over the ground one lies of itself, on earth made up under it. */
    private static final double RAISED = 1.2;
    private static final double METRE = 100;
    /** How much road it takes to climb over the ring, at least, from a junction or a street's end. */
    private static final double CLIMB = 16_000;

    private final Standards standards = new BeijingDefaults().standards();

    private Joined() {
    }

    public static void main(final String[] args) throws IOException {
        new Joined().made(Path.of(args[0]));
    }

    private void made(final Path written) throws IOException {
        final Roundabouts rounds = new Roundabouts(List.copyOf(new Rounds().all().values()));
        final MappedRoads with = rounds.in(new Rings().second(), standards);
        final OldCity city = new OldCity(with);
        final Set<String> avenues = city.avenues();
        final Crossroads crossroads = city.crossroads(avenues);
        final Network cut = crossroads.network();
        final Layout layout = new Layout(cut, standards);
        final Knitting knitting = new Knitting(layout);
        final List<Crossroads.Piece> pieces = crossroads.pieces();
        pieces.stream().filter(piece -> piece.road().asked() instanceof CommonRoad.Expressway).forEach(piece ->
                knitting.with(piece.road().name()));
        final Set<String> streets = pieces.stream().filter(piece -> avenues.contains(piece.was())).map(piece ->
                piece.road().name()).collect(Collectors.toCollection(TreeSet::new));
        final Loose loose = new Loose(layout, streets);
        streets.forEach(street -> {
            final Loose.Kept kept = loose.kept(street);
            knitting.with(street, kept.from(), kept.to());
        });
        new Links(layout).knitted(knitting);
        rounds.knitted(knitting, with.network(), layout, pieces);
        final Network joined = new Widening().widening(new Camber().unsaid(knitting.network()));
        knitting.said().forEach(System.out::println);
        final Spacing spacing = new Spacing(joined, standards);
        // once more, as a street that leaves another and joins it again moved after that had been brought to it
        final Network level = new Redrawing(new Layout(spacing.network(), standards), (road, s) -> 0).network();
        final Set<String> ring = level.roads().stream().filter(road -> road.asked() instanceof CommonRoad.Expressway)
                .map(Road::name).collect(Collectors.toCollection(TreeSet::new));
        final Set<String> down = new TreeSet<>(ring);
        rounds.under(with.network(), layout, pieces).stream().filter(road -> level.road(road).isPresent())
                .forEach(down::add);
        final Set<String> low = low(level, ring);
        final Raising.Raised raised = new Raising(standards, new Levels(CLEAR, RAISED)).raised(level, Set.of(),
                new Stated(new Dipping(new Layout(level, standards), down, Set.of(), low).elevations(),
                        new FlatLand()));
        Files.write(written, new Rings().raised(raised.network()));
        System.out.printf("%d roads, %.0f km, %d junctions, %d forks, %d crossings, of which left level %s%n",
                level.roads().size(), level.roads().stream().mapToDouble(road -> road.length().orElseThrow()).sum()
                        / 1_000 / METRE, level.junctions().size(), level.forks().size(), level.separations().size(),
                raised.left());
        System.out.println("the ring goes down under " + String.join(", ", low));
        System.out.println("not as high as is said: " + raised.unmet() + "; not brought to where they are to be: "
                + spacing.unmet() + "; wrong between them:");
        new Soundness(standards).faults(raised.network()).stream().map(Fault::said).forEach(System.out::println);
    }

    /** Whether a street bends too tightly for as short a climb as there is. */
    private boolean slow(final Requirement asked) {
        return asked instanceof CommonRoad.Lane || asked instanceof CommonRoad.Street street && street.at()
                == CommonRoad.Street.Speed.KMH_30;
    }

    /** The streets over the ring that have no road to climb it by, and those that slip roads come to by it. */
    private Set<String> low(final Network network, final Set<String> ring) {
        final Set<String> low = new TreeSet<>(Links.LEVEL);
        network.separations().stream().filter(over -> ring.contains(over.lower()) && !ring.contains(over.upper())
                && !(network.road(over.upper()).orElseThrow().asked() instanceof CommonRoad.Slip))
                .forEach(over -> {
                    final Road street = network.road(over.upper()).orElseThrow();
                    final double near = over.near().or(0.0);
                    if (slow(street.asked()) || near < CLIMB || street.length().orElseThrow() - near < CLIMB) {
                        low.add(street.name());
                    }
                });
        return low;
    }
}
