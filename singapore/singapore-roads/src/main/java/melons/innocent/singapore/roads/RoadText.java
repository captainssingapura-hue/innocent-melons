package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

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

    /** What is kept with this module. */
    public Expressways kept() {
        try (BufferedReader text = new BufferedReader(new InputStreamReader(
                RoadText.class.getResourceAsStream(KEPT), StandardCharsets.UTF_8))) {
            return read(text.lines().toList());
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }

    /** What {@code lines} say. */
    public Expressways read(final List<String> lines) {
        return new Reading().read(lines);
    }

    /** {@code expressways} as lines. */
    public List<String> written(final Expressways expressways) {
        return new Writing().written(expressways);
    }
}
