package melons.innocent.grounds.real;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * What covers the Earth at a latitude and longitude, by ESA WorldCover of 2021: a kind of cover to every 10 m or so,
 * worked out by its makers from a year of satellite pictures. Its files are kept outside the repository, in
 * {@code ~/.innocent-melons/cover/esa-worldcover} unless {@code -Dcover.cache=} says another folder; each covers three
 * degrees each way and is named by its south-west corner. Where a file is not there, nothing is said. The map is the
 * European Space Agency's, under the Creative Commons Attribution 4.0 licence; nothing of it is in the repository.
 */
public final class LandCover {

    private static final int DEGREES = 3;

    private final Path cache = Path.of(System.getProperty("cover.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "cover", "esa-worldcover").toString()));
    private final Map<String, CoverFile> files = new HashMap<>();

    /** The file that holds a latitude and longitude. */
    public Path file(final double north, final double east) {
        final int south = (int) Math.floor(north / DEGREES) * DEGREES;
        final int west = (int) Math.floor(east / DEGREES) * DEGREES;
        return cache.resolve(String.format(Locale.ROOT, "ESA_WorldCover_10m_2021_v200_%s%02d%s%03d_Map.tif", south < 0
                ? "S" : "N", Math.abs(south), west < 0 ? "W" : "E", Math.abs(west)));
    }

    /** Whether the file that holds a latitude and longitude is there. */
    public boolean had(final double north, final double east) {
        return Files.isRegularFile(file(north, east));
    }

    /** What covers a spot; none, where its file is not there or the map says nothing. */
    public Cover at(final double north, final double east) {
        if (!had(north, east)) {
            return Cover.NONE;
        }
        return Cover.NONE.of(files.computeIfAbsent(file(north, east).toString(), name -> new CoverFile(Path.of(name)))
                .written(north, east));
    }
}
