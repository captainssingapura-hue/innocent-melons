package melons.innocent.maps.aotai.road;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.StringTokenizer;

/**
 * A winding road as it is written down, a line to each thing said of it, eastward: where it {@code begins}, which way
 * it goes there, how high and how steeply; how far a leg {@code leaves} straight, each {@code corner} of it, and how
 * far it is {@code straight} before what comes next; each {@code hairpin}, where it begins, which way, how far round
 * and how far it turns; each {@code height} it comes to; and where it {@code ends}. This is the specification; what
 * found it is not.
 */
public record WindingText() {

    /** What is told of it so far, as it is read. */
    private static final class Told {

        private Optional<Winding.Stand> from = Optional.empty();
        private Optional<Winding.Stand> to = Optional.empty();
        private final List<Winding.Leg> legs = new ArrayList<>();
        private final List<Winding.Hairpin> hairpins = new ArrayList<>();
        private final List<Carriageway.Height> heights = new ArrayList<>();
        private List<Carriageway.Place> corners = new ArrayList<>();
        private double leaves;
    }

    /** The one written in the file called {@code file} beside this. */
    public Winding read(final String file) {
        try (InputStream in = WindingText.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("no winding road is written in " + file);
            }
            return told(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + file, failed);
        }
    }

    public Winding told(final String text) {
        final Told told = new Told();
        text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).forEach(line -> {
            final StringTokenizer words = new StringTokenizer(line);
            final String first = words.nextToken();
            final List<Double> said = new ArrayList<>();
            while (words.hasMoreTokens()) {
                said.add(Double.parseDouble(words.nextToken()));
            }
            told(told, first, said, line);
        });
        return new Winding(told.from.orElseThrow(), told.legs, told.hairpins, told.to.orElseThrow(), told.heights);
    }

    private void told(final Told told, final String what, final List<Double> said, final String line) {
        switch (what) {
            case "begins" -> told.from = Optional.of(stand(said));
            case "ends" -> told.to = Optional.of(stand(said));
            case "leaves" -> {
                told.leaves = said.getFirst();
                told.corners = new ArrayList<>();
            }
            case "corner" -> told.corners.add(new Carriageway.Place(said.get(0), said.get(1)));
            case "straight" -> told.legs.add(new Winding.Leg(told.leaves, told.corners, said.getFirst()));
            case "hairpin" -> told.hairpins.add(new Winding.Hairpin(said.get(0), said.get(1), said.get(2), said.get(3),
                    said.get(4)));
            case "height" -> told.heights.add(new Carriageway.Height(said.get(0), said.get(1)));
            default -> throw new IllegalArgumentException("not said of a winding road: " + line);
        }
    }

    private Winding.Stand stand(final List<Double> said) {
        return new Winding.Stand(said.get(0), said.get(1), said.get(2), said.get(3), said.get(4));
    }

    /** {@code winding} as it is written, {@code said} of it first. */
    public String text(final Winding winding, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\n").append(line("begins", winding.from()));
        for (int k = 0; k < winding.legs().size(); k++) {
            final Winding.Leg leg = winding.legs().get(k);
            text.append(String.format(Locale.ROOT, "leaves %.1f\n", leg.after()));
            leg.corners().forEach(corner -> text.append(String.format(Locale.ROOT, "corner %.1f %.1f\n", corner.x(),
                    corner.z())));
            text.append(String.format(Locale.ROOT, "straight %.1f\n", leg.before()));
            if (k < winding.hairpins().size()) {
                final Winding.Hairpin one = winding.hairpins().get(k);
                text.append(String.format(Locale.ROOT, "hairpin %.2f %.2f %.3f %.1f %.2f\n", one.x(), one.z(), one
                        .way(), one.radius(), one.turn()));
            }
        }
        text.append(line("ends", winding.to()));
        winding.heights().forEach(height -> text.append(String.format(Locale.ROOT, "height %.1f %.2f\n", height.along(),
                height.up())));
        return text.toString();
    }

    private String line(final String what, final Winding.Stand stand) {
        return String.format(Locale.ROOT, "%s %.3f %.3f %.4f %.3f %.3f\n", what, stand.x(), stand.z(), stand.way(),
                stand.up(), stand.rises());
    }
}
