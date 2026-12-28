package melons.innocent.earth.shapefiles;

import melons.innocent.earth.globe.Spot;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * A published shapefile in the archive it is published in, whichever folder of it that is in.
 *
 * @param archive it
 */
public record Shapefile(Path archive) {

    /** What is read of a file in the archive. */
    @FunctionalInterface
    private interface Reading<T> {

        T of(InputStream bytes) throws IOException;
    }

    /** The shapes, each of closed lines, in the order the table has them. */
    public List<List<List<Spot>>> shapes() {
        return new Shapes(read(".shp", InputStream::readAllBytes)).all();
    }

    /** What is said of each. */
    public Table table() {
        return new Table(read(".dbf", InputStream::readAllBytes));
    }

    /** What is said of those that have at least so much in a column, for a table of very many. */
    public Table table(final String column, final double least) {
        return new Table(read(".dbf", bytes -> new Sieve(column, least).of(bytes)));
    }

    private <T> T read(final String kind, final Reading<T> reading) {
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            final ZipEntry entry = zip.stream().filter(one -> one.getName().endsWith(kind)).findFirst().orElseThrow(() ->
                    new IllegalStateException("there is no " + kind + " in " + archive));
            try (InputStream bytes = zip.getInputStream(entry)) {
                return reading.of(bytes);
            }
        } catch (final IOException unread) {
            throw new IllegalStateException("a published map could not be read: " + archive, unread);
        }
    }
}
