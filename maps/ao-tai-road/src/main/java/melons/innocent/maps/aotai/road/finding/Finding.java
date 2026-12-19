package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.Carriageway;
import melons.innocent.maps.aotai.road.Ramp;
import melons.innocent.maps.aotai.road.RidgeRoad;
import melons.innocent.maps.aotai.road.Written;
import melons.innocent.maps.aotai.road.finding.Curved.Place;
import melons.innocent.maps.aotai.road.finding.Decks.Under;
import melons.innocent.maps.land.Plan;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the two carriageways from the road's west end to its first ramp and writes them down, in the folder given: run
 * when the road is to be laid out anew, and never by what reads it.
 */
public final class Finding {

    private static final double METRE = 100;
    /** Where along the crest the road begins, how far off that each carriageway does, and how high. */
    private static final double WEST = 700;
    private static final double BESIDE = 12;
    private static final double FIRST = 3_448;
    private static final double BEFORE = 200;
    private static final double TIGHTEST = 150;
    private static final double APART = 205;
    private static final double CHANGES = 60;
    private static final double SAMPLED = 1_000;
    private static final double EASY = 1.03;
    /** How high it is to be, by the crest: as roughly planned, but for the ramp being where that can stand. */
    private static final Plan PLAN = new Plan("as far as the first ramp", List.of(new Plan.Level(700, 3_448),
            new Plan.Level(2_900, 3_338), new Plan.Level(6_500, 3_446), new Plan.Level(7_500, 3_396), new Plan.Level(
                    8_300, 3_420), new Plan.Level(9_900, 3_350)));

    private final Country country = new Country(new AoTai());
    private final Ramp ramp = new Ramp();

    private Finding() {
    }

    public static void main(final String[] args) throws IOException {
        final Finding finding = new Finding();
        finding.written(Path.of(args[0]), "eastbound-1.txt", false);
        finding.written(Path.of(args[0]), "westbound-1.txt", true);
    }

    private void written(final Path folder, final String file, final boolean westbound) throws IOException {
        Files.writeString(folder.resolve(file), new Written().text(found(westbound), (westbound ? "Westbound"
                : "Eastbound") + ", from the west end to the first ramp: its left edge, in metres east and north of the"
                        + " map's middle; heights over the sea, so far from the west end"));
    }

    private Carriageway found(final boolean westbound) {
        final int side = westbound ? 1 : -1;
        final Decks decks = new Decks(APART, Carriageway.STEEPEST / METRE, CHANGES);
        final Pose there = ramp.westward(westbound).at();
        final double way = Math.toRadians(ramp.way());
        final double rises = side * -ramp.slope(westbound) / METRE;
        final var crest = country.crest();
        final var at = crest.at(WEST).at();
        final var on = crest.at(WEST + METRE).at();
        final double heads = Math.atan2(on.x() - at.x(), on.z() - at.z());
        final Search.Spot from = new Search.Spot(at.x() - side * BESIDE * Math.cos(heads), at.z() + side * BESIDE
                * Math.sin(heads), FIRST);
        final Place end = new Place(there.x() / METRE, there.z() / METRE);
        final List<Search.Spot> spots = new ArrayList<>(new Search(country, PLAN, side).found(from, new Search.Spot(end
                .x() - BEFORE * Math.sin(way), end.z() - BEFORE * Math.cos(way), ramp.west() - rises * BEFORE), ramp
                        .way()));
        spots.add(new Search.Spot(end.x(), end.z(), ramp.west()));
        final Settled settled = new Settled(country, PLAN, decks, side, TIGHTEST, eases());
        final Settled.Line line = settled.from(spots, new Settled.Ends(FIRST, ramp
                .west(), way, rises, Carriageway.RUN));
        final List<Place> places = line.places();
        final Place last = places.get(places.size() - 2);
        final Carriageway rough = new Carriageway("a carriageway", westbound, told(places.getFirst()), places.subList(1,
                places.size() - 2).stream().map(this::told).toList(), tenth(last.far(end)), List.of(
                        new Carriageway.Height(0, 0), new Carriageway.Height(1, 0)));
        return new Carriageway(rough.name(), westbound, rough.begins(), rough.corners(), rough.straight(),
                heights(rough, settled, rises));
    }

    /** The best heights for it, now that it is known exactly where it goes: those by the ramp left out. */
    private List<Carriageway.Height> heights(final Carriageway rough, final Settled settled, final double rises) {
        final Trace flat = rough.flat(ramp);
        final double length = flat.length();
        final List<Under> under = new ArrayList<>();
        final int parts = (int) (length / SAMPLED);
        for (int k = 0; k <= parts; k++) {
            final double along = length * k / parts;
            final End deck = flat.at(rough.westbound() ? length - along : along);
            final Pose middle = deck.across(deck.lanes().width() / 2);
            under.add(settled.under(along / METRE, new Place(middle.x() / METRE, middle.z() / METRE)));
        }
        final List<Decks.Height> heights = settled.decks().cheapest(under, FIRST, ramp.west(), rises, Carriageway.RUN);
        return heights.subList(0, heights.size() - 2).stream().map(height -> new Carriageway.Height(tenth(height
                .along()), Math.rint(height.up() * METRE) / METRE)).toList();
    }

    /** How long a bend of the road is eased, in metres, times how far round it goes: one is as the other is not. */
    private double eases() {
        final double round = TIGHTEST * METRE;
        return new Spiral(new Curvature(0), new Curvature(1 / round)).length(new Design(RidgeRoad.ALONG.speed(),
                Ramp.LANES.width())) * EASY * TIGHTEST / METRE;
    }

    private Carriageway.Place told(final Place place) {
        return new Carriageway.Place(tenth(place.x()), tenth(place.z()));
    }

    private double tenth(final double metres) {
        return Math.rint(metres * 10) / 10;
    }
}
