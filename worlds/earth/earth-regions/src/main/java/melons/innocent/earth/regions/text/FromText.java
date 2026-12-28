package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Place;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A study and its regions read from what {@link AsText} wrote, wherever it comes from: a text that is cut short, or
 * does not agree with itself, is refused, and no more memory is taken than the Earth needs.
 *
 * @param text the text
 */
public record FromText(String text) {

    /** The form it is written in: one more whenever a text of before could not be read any more. */
    static final int FORM = 1;
    /** What stands between several things said in one line. */
    static final String AND = "; ";

    /** What it tells. */
    public Told told() {
        final Lines lines = new Lines(text);
        try {
            return all(lines);
        } catch (final IllegalArgumentException | IndexOutOfBoundsException wrong) {
            throw new IllegalArgumentException("not to be read at line " + lines.number() + ": " + wrong.getMessage(),
                    wrong);
        }
    }

    private Told all(final Lines lines) {
        final String form = lines.after("earth regions,");
        if (!form.equals("form " + FORM)) {
            throw new IllegalArgumentException("another form than " + FORM + ": " + form);
        }
        final String name = lines.after("study");
        final String said = lines.after("  said");
        final Spot middle = spot(lines.after("  middle"));
        final int wide = Integer.parseInt(new Said(lines.after("  wide")).until(" km"));
        final List<String> read = new ArrayList<>();
        while (lines.at("  read ")) {
            read.add(lines.after("  read"));
        }
        final String mark = lines.after("mark");
        final Cells cells = new Grid(lines.after("cells")).cells();
        final int regions = Integer.parseInt(lines.after("regions"));
        final int borders = Integer.parseInt(lines.after("borders"));
        final int places = Integer.parseInt(lines.after("places"));
        final List<Region> found = new Regions(cells, lines).read(regions);
        final List<Border> drawn = IntStream.range(0, borders).mapToObj(one -> border(lines)).toList();
        final List<Place> known = places(lines);
        if (known.size() != places || !lines.after("end").equals("of " + name) || !lines.over()) {
            throw new IllegalArgumentException("it does not end as it began");
        }
        return new Told(mark, new OnLand(new Study(name, said, middle, wide, drawn, found, known, read), cells));
    }

    private Border border(final Lines lines) {
        final String name = lines.after("border");
        final String said = lines.after("  follows");
        final Follows follows = Arrays.stream(Follows.values()).filter(one -> one.said().equals(said)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no border follows " + said));
        final int over = Integer.parseInt(new Said(lines.after("  over")).until(" km"));
        final Degrees degrees = new Degrees();
        final List<Spot> line = lines.words("  ").stream().map(word -> {
            final Said spot = new Said(word);
            return new Spot(degrees.degrees(spot.until(",")), degrees.degrees(spot.rest()));
        }).toList();
        return new Border(name, follows, over, line);
    }

    private List<Place> places(final Lines lines) {
        final List<Place> places = new ArrayList<>();
        while (lines.at("places of ")) {
            final String said = lines.after("places of");
            final Place.Kind kind = Arrays.stream(Place.Kind.values()).filter(one -> one.said().equals(said))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("no place is " + said));
            while (lines.at("  ")) {
                final Said place = new Said(lines.after(" ").strip());
                final Spot spot = spot(place.until(" "));
                places.add(new Place(place.rest(), kind, spot));
            }
        }
        return places;
    }

    private Spot spot(final String word) {
        final Said said = new Said(word);
        return new Spot(Double.parseDouble(said.until(",")), Double.parseDouble(said.rest()));
    }
}
