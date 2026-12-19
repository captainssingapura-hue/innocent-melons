package melons.innocent.grounds.real;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Earth's height anywhere the cache has a file for, in metres over the sea, from the Copernicus GLO-30 files: one
 * to each degree of latitude and longitude, 3,600 points each way, the first of them on its north and west edges.
 * A height between points is the four round it weighed by how near each is.
 */
final class Elevation {

    private static final int POINTS = 3_600;

    private final Path cache;
    private final Map<String, Tiff> files = new HashMap<>();

    /** The cache the files are kept in: {@code -Delevation.cache=}, or a folder in the user's home. */
    Elevation() {
        this(Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30")));
    }

    Elevation(final Path cache) {
        this.cache = cache;
    }

    Path cache() {
        return cache;
    }

    /** The name of the file that holds the degree whose south-west corner is so far north and east. */
    String named(final int north, final int east) {
        return String.format("Copernicus_DSM_COG_10_%s%02d_00_%s%03d_00_DEM", north < 0 ? "S" : "N", Math.abs(north),
                east < 0 ? "W" : "E", Math.abs(east));
    }

    /** Whether the cache has the file for that degree. */
    boolean has(final int north, final int east) {
        return Files.isRegularFile(cache.resolve(named(north, east) + ".tif"));
    }

    private float point(final long down, final long across) {
        final int north = (int) (89 - Math.floorDiv(down, POINTS));
        final int east = (int) (Math.floorDiv(across, POINTS) - 180);
        final String name = named(north, east);
        final Tiff file = files.computeIfAbsent(name, one -> {
            final Path path = cache.resolve(one + ".tif");
            if (!Files.isRegularFile(path)) {
                throw new IllegalStateException("the elevation cache has no " + path + ": fetch it first, with"
                        + " -Dground.main=Fetch");
            }
            return new Tiff(path);
        });
        return file.at((int) Math.floorMod(across, POINTS), (int) Math.floorMod(down, POINTS));
    }

    /** How high the Earth is at a latitude and longitude, degrees north and east. */
    double metres(final double north, final double east) {
        final double down = (90 - north) * POINTS;
        final double across = (east + 180) * POINTS;
        final long row = (long) Math.floor(down);
        final long column = (long) Math.floor(across);
        final double y = down - row;
        final double x = across - column;
        return (1 - y) * ((1 - x) * point(row, column) + x * point(row, column + 1))
                + y * ((1 - x) * point(row + 1, column) + x * point(row + 1, column + 1));
    }
}
