package melons.innocent.beijing.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.mapping.RoadLines;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonStandard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.List;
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

    private static final String SECOND = "second-ring.txt";

    /** The 2nd Ring: its two carriageways, each going all the way round. */
    public MappedRoads second() {
        return second(kept());
    }

    /** What {@code lines} say of it. */
    public MappedRoads second(final List<String> lines) {
        return text().read(lines);
    }

    /** {@code made} of it, as lines. */
    public List<String> written(final MappedRoads made) {
        return text().written(made);
    }

    private RoadLines text() {
        return new RoadLines("Beijing's 2nd Ring", GOVERNED);
    }

    private List<String> kept() {
        try (BufferedReader text = new BufferedReader(new InputStreamReader(Rings.class.getResourceAsStream(SECOND),
                StandardCharsets.UTF_8))) {
            return text.lines().toList();
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }
}
