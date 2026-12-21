package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.LaidRoad;
import melons.innocent.grounds.works.under.Matching;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The groundworks of the road along the ridge that are specified so far, each written down beside the road's own
 * specification. Nothing here knows the land.
 */
public record RidgeGroundworks() implements StatelessFunctionalObject {

    /** All of them, as they are written: those under each section in a file of its own, and
     * then the towers of its ramps, which are for a section of either carriageway. */
    public List<Supporting> all() {
        final List<Landing> landings = new RidgeRoads().landings();
        final Stream<String> along = new RidgeRoads().map().sections().stream().map(one -> file(one.section().name()));
        final Stream<String> ramps = IntStream.rangeClosed(1, landings.size()).filter(k -> landings.get(k - 1)
                instanceof Ramp).mapToObj(this::file);
        return Stream.concat(along, ramps).flatMap(file -> read(file).stream()).toList();
    }

    /** Where the tower of a ramp is written down, the first from the west being one. */
    public String file(final int ramp) {
        return "ramp-" + ramp + ".txt";
    }

    /** Where those under a section are written down. */
    public String file(final String section) {
        return section.toLowerCase(Locale.ROOT).replace(' ', '-') + ".txt";
    }

    /** Those in a file; none, where nothing is written of a section yet. */
    private List<Supporting> read(final String file) {
        try (InputStream in = RidgeGroundworks.class.getResourceAsStream("groundwork/" + file)) {
            return in == null ? List.of() : new SupportingText().all(new String(in.readAllBytes(), StandardCharsets
                    .UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + file, failed);
        }
    }

    private LaidMap laidMap(final List<Supporting> works, final double datum) {
        return new LaidMap(new RidgeRoads().map(), works, new RidgeStandard().dressing(), datum);
    }

    /** Each with the road it supports on it, on a land whose height of nothing is so many centimetres over the sea. */
    public List<LaidRoad> laid(final double datum) {
        final List<Supporting> all = all();
        final LaidMap map = laidMap(all, datum);
        return all.stream().map(map::road).toList();
    }

    /** One that is written down or is yet to be, with the road on it. */
    public LaidRoad laid(final Supporting work, final double datum) {
        return laidMap(List.of(work), datum).road(work);
    }

    /** How they match the road. */
    public Matching matching() {
        return laidMap(all(), 0).matching();
    }
}
