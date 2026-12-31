package melons.innocent.maps.silverstone;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.listed.ListedGroundworks;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Edging;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;
import melons.innocent.road.sections.listed.Classes;
import melons.innocent.road.sections.listed.ListedRoads;
import melons.innocent.road.standard.race.RaceTrack;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Silverstone's racing circuit as it is raced round by the fastest cars, one lap of its longest way: its sections and
 * the groundwork under each, both written down beside this and read from there. It is a first drawing of it, along the
 * line a map has and on heights 30 m apart: its kerbs, its run-off, its pit lanes and its shorter ways round are not
 * on it yet, and it is as wide all the way round.
 */
public record SilverstoneCircuit() implements StatelessFunctionalObject {

    /** What it is called. */
    public static final String NAME = "Silverstone Circuit";
    /** Where it is written down, beside this: its sections, what those point at, and what is under them. */
    public static final String SECTIONS = "sections.tsv";
    public static final String PAGE = "roads.tsv";
    public static final String WORKS = "groundworks.tsv";
    private static final double LINE = 15;

    /** What the classes of road are called there. */
    public Classes classes() {
        return new Classes(Map.of("racing circuit", new RaceTrack(RaceTrack.Shape.CIRCUIT)));
    }

    /** The circuit, as it is written. */
    public RoadMap map() {
        return new ListedRoads(written(PAGE), written(SECTIONS)).map(classes());
    }

    /** One lap of it. */
    public MapWorks.Course lap(final MapWorks map) {
        return map.courses(NAME).getFirst();
    }

    /** What it has besides its pavement: a white line along either edge, and nothing beside it to drive into. */
    public Dressing dressing() {
        final Optional<Mark> line = Optional.of(new Mark(LINE, Mark.Paint.WHITE));
        return new Dressing(new Edging(), new Edging(), new Marks(line, Optional.empty(), line));
    }

    /** The groundworks, as they are written. */
    public List<Supporting> works() {
        return under(map());
    }

    /** The circuit on those, on land whose height of nothing is {@code datum} over the sea, in centimetres. */
    public LaidMap laid(final double datum) {
        final RoadMap map = map();
        return new LaidMap(map, under(map), dressing(), datum);
    }

    private List<Supporting> under(final RoadMap map) {
        return new ListedGroundworks(written(WORKS)).under(map);
    }

    private String written(final String name) {
        try (InputStream in = Optional.ofNullable(SilverstoneCircuit.class.getResourceAsStream(name)).orElseThrow(
                () -> new IllegalStateException("nothing is written down: " + name))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + name, failed);
        }
    }
}
