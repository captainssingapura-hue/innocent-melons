package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.SectionValues;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Reads what is said of sections of the expressways by hand, which no map has: each kind of thing by a word of its own
 * at the beginning of a line, so that there may be more of them.
 */
public record StatedText() implements StatelessFunctionalObject {

    private static final String KEPT = "stated.txt";
    private static final String ELEVATION = "elevation";
    /** Heights are told from the same place as the map's own are: the ground's, while it is flat. */
    private static final String DATUM = "datum";
    private static final double METRE = 100;

    /** The elevations kept with this module. */
    public SectionValues<Elevation> elevations() {
        try (InputStream text = StatedText.class.getResourceAsStream(KEPT)) {
            return elevations(new String(text.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }

    /** Those in {@code lines}. */
    public SectionValues<Elevation> elevations(final List<String> lines) {
        return new SectionValues<>(lines.stream().map(line -> line.split("\t")).filter(line -> line[0]
                .equals(ELEVATION)).map(line -> new SectionValues.Said<>(section(line), elevation(line))).toList());
    }

    private RoadSection section(final String[] line) {
        return new RoadSection(line[1], metres(line[2]), metres(line[3]));
    }

    private Elevation elevation(final String[] line) {
        return line[4].equals(DATUM) ? new Elevation.Absolute(metres(line[5])) : new Elevation.Relative(
                Elevation.Level.valueOf(line[4].toUpperCase(Locale.ROOT)), metres(line[5]));
    }

    private double metres(final String number) {
        return Double.parseDouble(number) * METRE;
    }
}
