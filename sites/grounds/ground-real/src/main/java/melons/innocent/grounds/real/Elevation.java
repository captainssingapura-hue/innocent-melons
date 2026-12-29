package melons.innocent.grounds.real;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Earth's height anywhere the cache has a file for, in metres over the sea, from the Copernicus GLO-30 files: one
 * to each degree of latitude and longitude, 3,600 points from north to south, the first of them on its north and west
 * edges. From west to east there are as many as the file says: 3,600 up to 50 degrees from the equator and fewer
 * beyond, where a degree is narrower. A height between points is the four round it weighed by how near each is.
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

    /** The file with the points so many rows down from the pole, in the degree so far east. */
    private Tiff file(final long down, final int east) {
        return files.computeIfAbsent(named((int) (89 - Math.floorDiv(down, POINTS)), east), one -> {
            final Path path = cache.resolve(one + ".tif");
            if (!Files.isRegularFile(path)) {
                throw new IllegalStateException("the elevation cache has no " + path + ": fetch it first, with"
                        + " -Dground.main=Fetch");
            }
            return new Tiff(path);
        });
    }

    /** The point of a row so many points east of the date line, there being {@code each} of them to a degree. */
    private float point(final long down, final long across, final int each) {
        return file(down, (int) (Math.floorDiv(across, each) - 180)).at((int) Math.floorMod(across, each), (int) Math
                .floorMod(down, POINTS));
    }

    /** How high the Earth is on a row, between the two of its points a longitude lies between. */
    private double on(final long down, final double east) {
        final int each = file(down, (int) Math.floor(east)).width();
        final double across = (east + 180) * each;
        final long column = (long) Math.floor(across);
        final double x = across - column;
        return (1 - x) * point(down, column, each) + x * point(down, column + 1, each);
    }

    /** How high the Earth is at a latitude and longitude, degrees north and east. */
    double metres(final double north, final double east) {
        final double down = (90 - north) * POINTS;
        final long row = (long) Math.floor(down);
        final double y = down - row;
        return (1 - y) * on(row, east) + y * on(row + 1, east);
    }
}
