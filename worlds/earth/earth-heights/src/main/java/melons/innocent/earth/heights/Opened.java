package melons.innocent.earth.heights;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.foreign.Arena;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * A file, read where it lies: only what is asked of it is fetched.
 *
 * @param file it
 */
record Opened(Path file) {

    /** Its bytes, there for as long as {@code kept} is. */
    Bytes bytes(final Arena kept) {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            return new Bytes(channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size(), kept));
        } catch (final IOException unread) {
            throw new UncheckedIOException("the file could not be read: " + file, unread);
        }
    }
}
