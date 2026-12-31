package melons.innocent.maps.pragser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Profile;

/**
 * The path round the lake as it is written down, beside this, in metres: a line for each of its corners, how far east
 * and how far north of the middle of the place it is; one for each place its height is told at, how far along it that
 * is and how high over the sea; and, by itself, what is under it.
 */
public record PathText() {

    private static final String PATH = "lake-path.txt";
    private static final String UNDER = "lake-path-groundwork.txt";
    private static final String CORNER = "corner ";
    private static final String HEIGHT = "height ";
    private static final double METRE = 100;

    /** Its corners as they are written. */
    List<Corner> corners() {
        return told(CORNER).stream().map(two -> new Corner(two[0], two[1])).toList();
    }

    /** Its heights as they are written. */
    List<Profile.Met> heights() {
        return told(HEIGHT).stream().map(two -> new Profile.Met(two[0], two[1])).toList();
    }

    /** The two figures of each line that begins so, in centimetres; any other line is passed over. */
    private List<double[]> told(final String begins) {
        return text(PATH).lines().filter(line -> line.startsWith(begins)).map(line -> line.substring(begins.length())
                .strip()).map(line -> new double[] {centimetres(line.substring(0, line.indexOf(' '))), centimetres(
                        line.substring(line.indexOf(' ') + 1))}).toList();
    }

    private double centimetres(final String metres) {
        return Math.rint(Double.parseDouble(metres.strip()) * METRE);
    }

    /** A path as it is to be written. */
    public String written(final LakePath path) {
        return Stream.concat(path.corners().stream().map(one -> line(CORNER, one.x(), one.z())), path.heights().stream()
                .map(one -> line(HEIGHT, one.along(), one.up()))).collect(Collectors.joining("\n"));
    }

    private String line(final String begins, final double one, final double other) {
        return String.format(Locale.ROOT, begins + "%.2f %.2f", one / METRE, other / METRE);
    }

    /** What is under it. */
    List<Supporting> under() {
        return new SupportingText().all(text(UNDER));
    }

    private String text(final String name) {
        try (InputStream in = Optional.ofNullable(PathText.class.getResourceAsStream(name)).orElseThrow(() ->
                new IllegalStateException("nothing is written down: " + name))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + name, failed);
        }
    }
}
