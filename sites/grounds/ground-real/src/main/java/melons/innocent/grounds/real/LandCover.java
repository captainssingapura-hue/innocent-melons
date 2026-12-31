package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.Numbers;
import java.util.stream.IntStream;
import melons.innocent.grounds.leaves.Cover;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What covers the Earth at a latitude and longitude, by ESA WorldCover of 2021: a kind of cover to every 10 m or so,
 * worked out by its makers from a year of satellite pictures. Its files are kept outside the repository, in
 * {@code ~/.innocent-melons/cover/esa-worldcover} unless {@code -Dcover.cache=} says another folder; each covers three
 * degrees each way and is named by its south-west corner. Where a file is not there, nothing is said. The map is the
 * European Space Agency's, under the Creative Commons Attribution 4.0 licence; nothing of it is in the repository.
 */
public final class LandCover {

    private static final int DEGREES = 3;
    /** How far round a place its cover is wanted too, in metres: an edge wanders, and a block looks over its own. */
    private static final double ROUND = 500;

    private final Path cache = Path.of(System.getProperty("cover.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "cover", "esa-worldcover").toString()));
    private final Map<Long, Optional<CoverFile>> files = new ConcurrentHashMap<>();
    private final Optional<Unbuilt> unbuilt;

    /** As it was made. */
    public LandCover() {
        this(Optional.empty());
    }

    /** As it was made, but for what it has as built on and {@code unbuilt} knows better. */
    LandCover(final Optional<Unbuilt> unbuilt) {
        this.unbuilt = unbuilt;
    }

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

    /** All of a place and a little round it, as a leaf of its land; nothing known, where its file is not there. */
    CoverGrid over(final Place place) {
        if (!had(place.north(), place.east())) {
            return new CoverGrid();
        }
        final int west = square(place.east(-place.wide() / 2 - ROUND));
        final int south = square(place.north(-place.deep() / 2 - ROUND));
        final int columns = square(place.east(place.wide() / 2 + ROUND)) + 1 - west;
        final int rows = square(place.north(place.deep() / 2 + ROUND)) + 1 - south;
        final byte[] written = new byte[columns * rows];
        IntStream.range(0, written.length).parallel().forEach(at -> written[at] = (byte) at((south + at / columns + 0.5)
                / CoverGrid.SQUARES, (west + at % columns + 0.5) / CoverGrid.SQUARES).written());
        return new CoverGrid(west, south, columns, rows, new Numbers(written));
    }

    private int square(final double degrees) {
        return (int) Math.floor(degrees * CoverGrid.SQUARES);
    }

    /** What covers a spot; none, where its file is not there or the map says nothing. */
    public Cover at(final double north, final double east) {
        final long south = (long) Math.floor(north / DEGREES);
        final long west = (long) Math.floor(east / DEGREES);
        // asked of once for each file: whether it is there is not looked up again for every spot
        final Cover said = files.computeIfAbsent(south * 1_000 + west, key -> had(north, east) ? Optional.of(
                new CoverFile(file(north, east))) : Optional.empty()).map(file -> Cover.NONE.of(file
                        .written(north, east))).orElse(Cover.NONE);
        return said == Cover.BUILT ? unbuilt.map(known -> known.at(north, east)).orElse(said) : said;
    }
}
