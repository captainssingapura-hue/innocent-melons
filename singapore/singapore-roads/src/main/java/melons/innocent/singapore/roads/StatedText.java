package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.SectionValues;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Reads what is said of sections of the expressways by hand, which no map has: each kind of thing by a word of its own
 * at the beginning of a line, so that there may be more of them.
 */
public record StatedText() implements StatelessFunctionalObject {

    private static final String KEPT = "stated.txt";
    private static final String ELEVATION = "elevation";
    private static final String LINING = "lining";
    private static final String LINED = "lined";
    private static final String ASIDE = "aside";
    /** Heights are told from the same place as the map's own are: the ground's, while it is flat. */
    private static final String DATUM = "datum";
    private static final double METRE = 100;

    /** The elevations kept with this module. */
    public SectionValues<Elevation> elevations() {
        return elevations(kept());
    }

    /** Those in {@code lines}. */
    public SectionValues<Elevation> elevations(final List<String> lines) {
        return new SectionValues<>(said(lines, ELEVATION).map(line -> new SectionValues.Said<>(section(line),
                elevation(line))).toList());
    }

    /** What tunnels are lined with, as kept with this module. */
    public SectionValues<Lining> linings() {
        return linings(kept());
    }

    /** The same, in {@code lines}: what each lining is said once, by its name, and then which sections have it. */
    public SectionValues<Lining> linings(final List<String> lines) {
        final Map<String, Lining> linings = said(lines, LINING).map(this::lining).collect(Collectors.toMap(Lining::name,
                lining -> lining));
        return new SectionValues<>(said(lines, LINED).map(line -> new SectionValues.Said<>(section(line),
                Optional.ofNullable(linings.get(line[4])).orElseThrow(() -> new IllegalArgumentException(line[1]
                        + " is lined with " + line[4] + ", and what that is is not said")))).toList());
    }

    /** How far to its left a road stands at least, for room, in centimetres: where it cannot be worked out. */
    public SectionValues<Double> asides() {
        return new SectionValues<>(said(kept(), ASIDE).map(line -> new SectionValues.Said<>(section(line),
                metres(line[4]))).toList());
    }

    private List<String> kept() {
        try (InputStream text = StatedText.class.getResourceAsStream(KEPT)) {
            return new String(text.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (final IOException unread) {
            throw new UncheckedIOException(unread);
        }
    }

    private Stream<String[]> said(final List<String> lines, final String what) {
        return lines.stream().map(line -> line.split("\t")).filter(line -> line[0].equals(what));
    }

    private Lining lining(final String[] line) {
        return new Lining(line[1], metres(line[2]), Arrays.stream(line).skip(3).map(this::course).toList());
    }

    private Lining.Course course(final String said) {
        final String[] parts = said.split(" ");
        return new Lining.Course(metres(parts[0]), metres(parts[1]), parts[2], Double.parseDouble(parts[3]));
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
