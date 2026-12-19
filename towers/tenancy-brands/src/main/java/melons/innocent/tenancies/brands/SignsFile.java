package melons.innocent.tenancies.brands;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Where a map's file of signs is, outside the repository, and what it says: the file {@code -Dsigns.file=} names, else
 * {@code ~/.innocent-melons/signs/<map>.signs}. A file that is not there says nothing; one that cannot be read says so
 * among its problems. Read once, when the map is set up. Its form is {@link Overrides}'s.
 *
 * @param path the file
 */
public record SignsFile(Path path) {

    /** The file of the map called {@code map}, where it is said to be or usually is. */
    public SignsFile(final String map) {
        this(System.getProperty("signs.file") != null ? Path.of(System.getProperty("signs.file"))
                : Path.of(System.getProperty("user.home"), ".innocent-melons", "signs", map + ".signs"));
    }

    /** What it says; nothing, where it is not there. */
    public Overrides overrides() {
        if (!Files.isRegularFile(path)) {
            return new Overrides();
        }
        try {
            return new Overrides(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            return new Overrides(List.of(), List.of(path + " could not be read: " + failed.getMessage()));
        }
    }
}
