package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.mapping.RoadLines;

import melons.innocent.road.spec.Network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * The expressways kept as text, a line to each thing, its parts apart by tabs: what the making wrote and the map
 * reads. Derived from OpenStreetMap: map data (c) OpenStreetMap contributors, available under the Open Database
 * License (ODbL), and so is the text.
 */
public record RoadText() implements StatelessFunctionalObject {

    private static final String KEPT = "expressways.txt";
    private static final String RAISED = "raised.txt";
    private static final RoadLines LINES = new RoadLines("Singapore's expressways", Expressways.GOVERNED);

    /** What is kept with this module. */
    public Expressways kept() {
        return read(lines(KEPT));
    }

    /**
     * The expressways done so far, all of each ({@link Entire}), with how high every road of them is: worked out once,
     * which takes a minute or more, and kept.
     */
    public Network raised() {
        return raised(lines(RAISED));
    }

    private List<String> lines(final String kept) {
        try (BufferedReader text = new BufferedReader(new InputStreamReader(
                RoadText.class.getResourceAsStream(kept), StandardCharsets.UTF_8))) {
            return text.lines().toList();
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }

    /** What {@code lines} say. */
    public Expressways read(final List<String> lines) {
        return new Expressways(LINES.read(lines));
    }

    /** {@code expressways} as lines. */
    public List<String> written(final Expressways expressways) {
        return LINES.written(expressways.mapped());
    }

    /** A network of them that has been raised, as lines. */
    public List<String> written(final Network raised) {
        return LINES.written(raised);
    }

    /** What such lines say. */
    public Network raised(final List<String> lines) {
        return LINES.raised(lines);
    }
}
