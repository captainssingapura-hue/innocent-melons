package melons.innocent.beijing.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.mapping.Middle;
import melons.innocent.road.mapping.RoadLines;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.tracing.Trace;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Beijing's ring roads, as the text kept with this module has them. Derived from OpenStreetMap: map data (c)
 * OpenStreetMap contributors, available under the Open Database License (ODbL), and so is the text.
 */
public record Rings() implements StatelessFunctionalObject {

    /** China, where traffic keeps right; with no standard of its own here yet, it has the common one. */
    public static final Authority CHINA = new Authority("China", Optional.of(CommonStandard.ANYONE), Side.RIGHT);
    public static final Authority BEIJING = new Authority("Beijing", Optional.of(CHINA), Side.RIGHT);
    /** Whose they are, in the year the map they were made from is of. */
    public static final Governed GOVERNED = new Governed(BEIJING, Year.of(2026));

    /** The map's middle: the city's, near the Forbidden City's south gate. */
    public static final Middle MIDDLE = new Middle(39.904, 116.39, 11_103_500);

    private static final String SECOND = "second-ring.txt";
    private static final String RAISED = "second-ring-raised.txt";
    private static final String JOINED = "ring-and-avenues.txt";
    private static final String CITY = "old-city.txt";
    private static final String CHAOYANGMEN = "chaoyangmen.txt";
    private static final String JUNCTIONS = "old-city-junctions.txt";
    private static final String INTERCHANGES = "second-ring-interchanges.txt";

    /** The 2nd Ring: its two carriageways, each going all the way round. */
    public MappedRoads second() {
        return second(kept(SECOND));
    }

    /** What {@code lines} say of it. */
    public MappedRoads second(final List<String> lines) {
        return text().read(lines);
    }

    /** The 2nd Ring and the old city's streets, ending at the junctions where they meet. */
    public MappedRoads city() {
        return text().read(kept(CITY));
    }

    /** The 2nd Ring and the streets that cross it, each as high as it lies: what is built. */
    public Network raised() {
        return text().raised(kept(RAISED));
    }

    /**
     * The 2nd Ring and the old city's avenues, with their junctions, joined by the slip roads at Fuxingmen and
     * Jianguomen, each as high as it lies: what is built.
     */
    public Network joined() {
        return text().raised(kept(JOINED));
    }

    /** Chaoyangmen's roundabout over the ring with only what is round it, each road as high as it lies. */
    public Network chaoyangmen() {
        return text().raised(kept(CHAOYANGMEN));
    }

    /** Where its interchanges are, by their names, going with the clock. */
    public Map<String, Trace.Place> interchanges() {
        return places(INTERCHANGES);
    }

    /** Where the old city's junctions are that have a name of their own. */
    public Map<String, Trace.Place> junctions() {
        return places(JUNCTIONS);
    }

    private Map<String, Trace.Place> places(final String name) {
        final Map<String, Trace.Place> places = new LinkedHashMap<>();
        kept(name).stream().filter(line -> !line.startsWith("#")).map(line -> line.split("\t"))
                .forEach(line -> places.put(line[0], MIDDLE.place(Double.parseDouble(line[1]),
                        Double.parseDouble(line[2]))));
        return places;
    }

    /** {@code made} of it, as lines. */
    public List<String> written(final MappedRoads made) {
        return text().written(made);
    }

    /** The {@code network} of it that has been raised, as lines. */
    public List<String> raised(final Network network) {
        return text().written(network);
    }

    private RoadLines text() {
        return new RoadLines("Beijing's 2nd Ring", GOVERNED);
    }

    private List<String> kept(final String name) {
        try (BufferedReader text = new BufferedReader(new InputStreamReader(Rings.class.getResourceAsStream(name),
                StandardCharsets.UTF_8))) {
            return text.lines().toList();
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }
}
