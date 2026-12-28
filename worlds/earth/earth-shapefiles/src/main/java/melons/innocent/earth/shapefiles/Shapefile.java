package melons.innocent.earth.shapefiles;

import melons.innocent.earth.globe.Spot;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * A published shapefile in the archive it is published in, which is called as the files in it are.
 *
 * @param archive it
 */
public record Shapefile(Path archive) {

    private static final String ARCHIVED = ".zip";

    /** The shapes, each of closed lines, in the order the table has them. */
    public List<List<List<Spot>>> shapes() {
        return new Shapes(bytes(".shp")).all();
    }

    /** What is said of each. */
    public Table table() {
        return new Table(bytes(".dbf"));
    }

    private byte[] bytes(final String kind) {
        final String called = archive.getFileName().toString();
        if (!called.endsWith(ARCHIVED)) {
            throw new IllegalStateException("not an archive: " + archive);
        }
        final String name = called.substring(0, called.length() - ARCHIVED.length()) + kind;
        try (ZipFile zip = new ZipFile(archive.toFile())) {
            final ZipEntry entry = zip.getEntry(name);
            if (entry == null) {
                throw new IllegalStateException("there is no " + name + " in " + archive);
            }
            return zip.getInputStream(entry).readAllBytes();
        } catch (final IOException unread) {
            throw new IllegalStateException("a published map could not be read: " + archive, unread);
        }
    }
}
