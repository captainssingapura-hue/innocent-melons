package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidRoad;
import melons.innocent.grounds.works.under.Matching;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The groundworks of the road along the ridge that are specified so far, each written down beside the road's own
 * specification. Nothing here knows the land.
 */
public record RidgeGroundworks() implements StatelessFunctionalObject {

    private static final double METRE = 100;

    /** All of them, as they are written: those under each section in a file of its own, and
     * then the towers of its ramps, which are for a section of either carriageway. */
    public List<Supporting> all() {
        final Stream<String> along = new RidgeRoads().map().sections().stream().map(one -> file(one.section().name()));
        final Stream<String> ramps = IntStream.rangeClosed(1, new RidgeRoads().ramps().size()).mapToObj(this::file);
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

    /** The road's sections, by their names, each with what it has besides its pavement. */
    private Map<String, LaidRoad.Of> sections() {
        final RoadMap map = new RidgeRoads().map();
        final Dressing usual = new RidgeStandard().dressing();
        return map.sections().stream().map(one -> new LaidRoad.Of((PlainSection) one.section(), map.dressed(one).or(
                usual))).collect(Collectors.toMap(one -> one.section().name(), Function.identity()));
    }

    /** Each with the road it supports on it, on a land whose height of nothing is so many centimetres over the sea. */
    public List<LaidRoad> laid(final double datum) {
        final Map<String, LaidRoad.Of> sections = sections();
        return all().stream().map(work -> laid(work, sections, datum)).toList();
    }

    /** One that is written down or is yet to be, with the road on it. */
    public LaidRoad laid(final Supporting work, final double datum) {
        return laid(work, sections(), datum);
    }

    private LaidRoad laid(final Supporting work, final Map<String, LaidRoad.Of> sections, final double datum) {
        return new LaidRoad(work, work.supports().stream().map(part -> {
            if (!sections.containsKey(part.of())) {
                throw new IllegalStateException("the road has no section called " + part.of());
            }
            return sections.get(part.of());
        }).toList(), datum);
    }

    /** How they match the road. */
    public Matching matching() {
        return new Matching(sections().values().stream().collect(Collectors.toMap(one -> one.section().name(),
                one -> ((Lengthwise) one.section().works()).length() / METRE)), all());
    }
}
