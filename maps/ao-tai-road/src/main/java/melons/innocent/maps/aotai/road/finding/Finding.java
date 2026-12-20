package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.Carriageway;
import melons.innocent.maps.aotai.road.Landing;
import melons.innocent.maps.aotai.road.RidgeStandard;
import melons.innocent.maps.aotai.road.Ramp;
import melons.innocent.maps.aotai.road.RidgeRoad;
import melons.innocent.maps.aotai.road.Written;
import melons.innocent.maps.aotai.road.finding.Curved.Place;
import melons.innocent.maps.aotai.road.finding.Decks.Meets;
import melons.innocent.maps.aotai.road.finding.Decks.Under;
import melons.innocent.maps.aotai.road.finding.Search.Spot;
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
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Finds the two carriageways along a stretch and writes them down, in the folder given: run when that is to be laid out
 * anew, and never by what reads it. The stretch is said by its number after the folder; several may be.
 */
public final class Finding {

    private static final double METRE = 100;
    /** Where along the crest the road begins, how far off that each carriageway does, and how high. */
    private static final double WEST = 700;
    private static final double BESIDE = 12;
    private static final double FIRST = 3_448;
    /** How far from a ramp a line is sought to, the rest being straight. */
    private static final double BEFORE = 200;
    private static final double TIGHTEST = 150;
    private static final double APART = 205;
    private static final double CHANGES = 60;
    private static final double SAMPLED = 1_000;
    private static final double EASY = 1.03;
    /** How far to either side of its way a line may set out from a ramp; and where the road begins, of east. */
    private static final double SET = 20;
    private static final double OPEN = 89;
    private static final double EAST = 90;

    private final Country country = new Country(new AoTai());

    private Finding() {
    }

    public static void main(final String[] args) throws IOException {
        final Finding finding = new Finding();
        for (int k = 1; k < args.length; k++) {
            final Stretch stretch = new Stretches().stretch(Integer.parseInt(args[k]));
            finding.written(Path.of(args[0]), stretch, false);
            finding.written(Path.of(args[0]), stretch, true);
        }
    }

    private void written(final Path folder, final Stretch stretch, final boolean westbound) throws IOException {
        final String way = westbound ? "Westbound" : "Eastbound";
        Files.writeString(folder.resolve(way.toLowerCase(Locale.ROOT) + "-" + stretch.number() + ".txt"), new Written()
                .text(found(stretch, westbound), way + ", " + stretch.plan().name() + ": its left edge, in metres east"
                        + " and north of the map's middle; heights over the sea, so far from the west end"));
    }

    private Carriageway found(final Stretch stretch, final boolean westbound) {
        final int side = westbound ? 1 : -1;
        final Landing east = stretch.east();
        final Meets last = new Meets(east.west(westbound), east.rises(westbound), Carriageway.RUN);
        final Spot to = spot(east.westward(westbound), east.west(westbound));
        final Optional<Spot> ramp = stretch.west().map(west -> spot(west.eastward(westbound), west.east()));
        final Meets first = stretch.west().map(west -> new Meets(west.east(), west.rises(westbound), Carriageway.RUN))
                .orElse(new Meets(FIRST, 0, 0));
        final double leaves = stretch.west().map(Ramp::way).orElse(EAST);
        final Spot from = ramp.map(at -> on(at, leaves, first.rises(), BEFORE)).orElseGet(() -> open(side));
        final List<Spot> spots = new ArrayList<>(new Search(country, stretch.plan(), side).found(from, leaves, ramp
                .isPresent() ? SET : OPEN, on(to, east.way(), last.rises(), -BEFORE), east.way()));
        ramp.ifPresent(spots::addFirst);
        spots.add(to);
        final Settled settled = new Settled(country, stretch.plan(), new Decks(APART, Carriageway.STEEPEST / METRE,
                CHANGES), side, TIGHTEST, eases());
        final List<Place> places = settled.from(spots, new Settled.Ends(first, last, ramp.isPresent() ? OptionalDouble
                .of(Math.toRadians(leaves)) : OptionalDouble.empty(), Math.toRadians(east.way()))).places();
        final int begun = ramp.isPresent() ? 2 : 1;
        final Optional<Carriageway.Place> begins = ramp.isPresent() ? Optional.empty() : Optional.of(told(places
                .getFirst()));
        final double after = ramp.isPresent() ? tenth(places.get(0).far(places.get(1))) : 0;
        final double before = tenth(places.get(places.size() - 2).far(places.getLast()));
        final List<Carriageway.Place> corners = places.subList(begun, places.size() - 2).stream().map(this::told)
                .toList();
        final Carriageway rough = new Carriageway("a carriageway", westbound, begins, after, corners, before, List.of(
                new Carriageway.Height(0, 0), new Carriageway.Height(1, 0)));
        return new Carriageway(rough.name(), westbound, begins, after, corners, before, heights(rough, stretch, settled,
                first, last));
    }

    private Spot spot(final End end, final double up) {
        return new Spot(end.at().x() / METRE, end.at().z() / METRE, up);
    }

    /** So far on from a place by the way it heads, in degrees, and as it rises. */
    private Spot on(final Spot at, final double heads, final double rises, final double metres) {
        final double way = Math.toRadians(heads);
        return new Spot(at.x() + metres * Math.sin(way), at.z() + metres * Math.cos(way), at.up() + metres * rises);
    }

    /** Where a carriageway begins at the road's west end, beside the crest. */
    private Spot open(final int side) {
        final var at = country.crest().at(WEST).at();
        final var on = country.crest().at(WEST + METRE).at();
        final double heads = Math.atan2(on.x() - at.x(), on.z() - at.z());
        return new Spot(at.x() - side * BESIDE * Math.cos(heads), at.z() + side * BESIDE * Math.sin(heads), FIRST);
    }

    /** The best heights for it, now that it is known exactly where it goes: those by the ramps left out. */
    private List<Carriageway.Height> heights(final Carriageway rough, final Stretch stretch, final Settled settled,
                                             final Meets first, final Meets last) {
        final Trace flat = rough.flat(stretch.west(), stretch.east());
        final double length = flat.length();
        final List<Under> under = new ArrayList<>();
        final int parts = (int) (length / SAMPLED);
        for (int k = 0; k <= parts; k++) {
            final double along = length * k / parts;
            final End deck = flat.at(rough.westbound() ? length - along : along);
            final Pose middle = deck.across(deck.lanes().width() / 2);
            under.add(settled.under(along / METRE, new Place(middle.x() / METRE, middle.z() / METRE)));
        }
        final List<Decks.Height> heights = settled.decks().cheapest(under, first, last);
        return heights.subList(stretch.west().isPresent() ? 2 : 0, heights.size() - 2).stream().map(height ->
                new Carriageway.Height(tenth(height.along()), Math.rint(height.up() * METRE) / METRE)).toList();
    }

    /** How long a bend of the road is eased, in metres, times how far round it goes: one is as the other is not. */
    private double eases() {
        final double round = TIGHTEST * METRE;
        return new Spiral(new Curvature(0), new Curvature(1 / round)).length(new Design(RidgeRoad.ALONG.speed(),
                new RidgeStandard().lanes().width())) * EASY * TIGHTEST / METRE;
    }

    private Carriageway.Place told(final Place place) {
        return new Carriageway.Place(tenth(place.x()), tenth(place.z()));
    }

    private double tenth(final double metres) {
        return Math.rint(metres * 10) / 10;
    }
}
