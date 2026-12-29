package melons.innocent.grounds.real;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/**
 * How high the trees of the Earth are, to ten metres, wherever the cache has a file that says: ETH Zurich's map of
 * 2020 (Lang, Jetz, Schindler and Wegner, 2023, under the Creative Commons Attribution 4.0 licence), of which nothing
 * is in the repository. Each file of the cache's folder ({@code -Dcanopy.cache=}) says itself where on the Earth it
 * lies, so it may be a published one or a piece of one. {@code -Dland.canopy=false}, there is none.
 *
 * <p>It is to be believed only where there are trees: it has a field of maize as high as an orchard.
 */
final class TreeHeights {

    private final List<TreeHeightFile> files = new ArrayList<>();

    TreeHeights() {
        this(Path.of(System.getProperty("canopy.cache", Path.of(System.getProperty("user.home"), ".innocent-melons",
                "cover", "eth-canopy-height").toString())), !"false".equals(System.getProperty("land.canopy")));
    }

    TreeHeights(final Path cache, final boolean wanted) {
        if (wanted && Files.isDirectory(cache)) {
            try (DirectoryStream<Path> all = Files.newDirectoryStream(cache, "*.tif")) {
                all.forEach(file -> files.add(new TreeHeightFile(file)));
            } catch (final IOException failed) {
                throw new UncheckedIOException(failed);
            }
        }
    }

    /** Whether all of a place is in its files. */
    boolean had(final Place place) {
        for (int corner = 0; corner < 4; corner++) {
            final double north = place.north((corner / 2 - 0.5) * place.deep());
            final double east = place.east((corner % 2 - 0.5) * place.wide());
            if (files.stream().noneMatch(file -> file.holds(north, east))) {
                return false;
            }
        }
        return true;
    }

    /** How many metres high the trees are at a latitude and longitude; nothing, where that is not known. */
    OptionalInt metres(final double north, final double east) {
        for (final TreeHeightFile file : files) {
            if (file.holds(north, east)) {
                return file.metres(north, east);
            }
        }
        return OptionalInt.empty();
    }
}
