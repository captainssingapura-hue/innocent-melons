package melons.innocent.maps.aotai.road;

import melons.innocent.maps.aotai.road.Carriageway.Height;
import melons.innocent.maps.aotai.road.Carriageway.Place;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A carriageway as it is written down, a line to each thing said of it: where it {@code begins} or how far from a ramp
 * it {@code leaves} straight, each {@code corner}, how far it is {@code straight} before the next ramp, and each
 * {@code height} it comes to. This is the specification; what found it is not.
 */
public record Written() {

    /** The one written in the file called {@code file} beside this. */
    public Carriageway read(final String file, final String name, final boolean westbound) {
        try (InputStream in = Written.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("no carriageway is written in " + file);
            }
            return told(new String(in.readAllBytes(), StandardCharsets.UTF_8), name, westbound);
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + file, failed);
        }
    }

    Carriageway told(final String text, final String name, final boolean westbound) {
        final List<Place> corners = new ArrayList<>();
        Optional<Place> begins = Optional.empty();
        double leaves = 0;
        final List<Height> heights = new ArrayList<>();
        double straight = 0;
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] said = line.trim().split("\\s+");
            final double first = Double.parseDouble(said[1]);
            switch (said[0]) {
                case "begins" -> begins = Optional.of(new Place(first, Double.parseDouble(said[2])));
                case "leaves" -> leaves = first;
                case "corner" -> corners.add(new Place(first, Double.parseDouble(said[2])));
                case "straight" -> straight = first;
                case "height" -> heights.add(new Height(first, Double.parseDouble(said[2])));
                default -> throw new IllegalArgumentException("not said of a carriageway: " + line);
            }
        }
        return new Carriageway(name, westbound, begins, leaves, corners, straight, heights);
    }

    /** {@code carriageway} as it is written, {@code said} of it first. */
    public String text(final Carriageway carriageway, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\n");
        carriageway.begins().ifPresentOrElse(place -> text.append(line("begins", place.x(), place.z())), () -> text
                .append(String.format(Locale.ROOT, "leaves %.1f%n", carriageway.after())));
        carriageway.corners().forEach(corner -> text.append(line("corner", corner.x(), corner.z())));
        text.append(String.format(Locale.ROOT, "straight %.1f%n", carriageway.before()));
        carriageway.heights().forEach(height -> text.append(line("height", height.along(), height.up())));
        return text.toString().replace("\r\n", "\n");
    }

    private String line(final String what, final double one, final double other) {
        return String.format(Locale.ROOT, "%s %.1f %.2f%n", what, one, other);
    }
}
