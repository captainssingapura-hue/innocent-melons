package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.term.Fact;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.zip.CRC32;

/**
 * Bakes kept on disk, each a file named by the one word of everything that made it, so a thing described otherwise is
 * looked for elsewhere and nothing stale is found: in a folder of their own beside the figures that are baked ahead and
 * kept, outside any repository. They are no assets but what was worked out, kept against working it out again, and may
 * be thrown away at any time. Each is written whole and then put in place; one that cannot be read whole is taken for
 * none.
 */
public final class BakeShelf {

    private static final int MAGIC = 0x4249_4B44;
    private static final int VERSION = 1;
    private static final int HEADING = 5 * Integer.BYTES + Double.BYTES;
    private static final String KEPT = ".bake";

    private final Path folder;

    /** The shelf under the folder {@code -Dbaked.dir} says, or the user's {@code .cache/innocent-melons/baked}. */
    public BakeShelf() {
        this(Path.of(System.getProperty("baked.dir", Path.of(System.getProperty("user.home"), ".cache",
                "innocent-melons", "baked").toString())).resolve("pictures"));
    }

    /** The shelf in the folder {@code folder}. */
    public BakeShelf(final Path folder) {
        this.folder = folder;
    }

    private Path where(final String word) {
        return folder.resolve(word + KEPT);
    }

    /**
     * What is kept as {@code word}, of {@code facts} and so many points across and down: none, where none is,
     * whole.
     */
    Optional<Bake> taken(final String word, final int width, final int height, final List<Fact> facts) {
        final Path at = where(word);
        if (!Files.isRegularFile(at)) {
            return Optional.empty();
        }
        try {
            return read(ByteBuffer.wrap(Files.readAllBytes(at)), width, height, facts);
        } catch (final IOException | RuntimeException unread) {
            return Optional.empty();
        }
    }

    private Optional<Bake> read(final ByteBuffer bytes, final int width, final int height, final List<Fact> facts) {
        final int whole = HEADING + facts.size() * width * height * Integer.BYTES;
        if (bytes.remaining() != whole || bytes.getInt() != MAGIC || bytes.getInt() != VERSION
                || bytes.getInt() != shape(width, height) || bytes.getInt() != facts.size()) {
            return Optional.empty();
        }
        final int sum = bytes.getInt();
        if (sum != summed(bytes.duplicate())) {
            return Optional.empty();
        }
        final double mean = bytes.getDouble();
        final List<int[]> pictures = new ArrayList<>();
        for (int one = 0; one < facts.size(); one++) {
            final int[] points = new int[width * height];
            bytes.asIntBuffer().get(points);
            bytes.position(bytes.position() + points.length * Integer.BYTES);
            pictures.add(points);
        }
        return Optional.of(new Bake(width, height, facts, pictures, mean));
    }

    /** One number for how many points across and down: across, and over that how many down where it is not as many. */
    private int shape(final int width, final int height) {
        return width == height ? width : height << Short.SIZE | width;
    }

    private int summed(final ByteBuffer rest) {
        final CRC32 sum = new CRC32();
        sum.update(rest);
        return (int) sum.getValue();
    }

    /** {@code bake} kept as {@code word}; whether it could be. */
    boolean put(final String word, final Bake bake) {
        final int each = bake.width() * bake.height() * Integer.BYTES;
        final ByteBuffer bytes = ByteBuffer.allocate(HEADING + bake.pictures().size() * each);
        bytes.putInt(MAGIC).putInt(VERSION).putInt(shape(bake.width(), bake.height())).putInt(bake.facts().size())
                .putInt(0).putDouble(bake.mean());
        for (final int[] picture : bake.pictures()) {
            bytes.asIntBuffer().put(picture);
            bytes.position(bytes.position() + each);
        }
        bytes.flip();
        final int summedAt = 4 * Integer.BYTES;
        bytes.putInt(summedAt, summed(bytes.duplicate().position(summedAt + Integer.BYTES)));
        try {
            Files.createDirectories(folder);
            final Path part = Files.createTempFile(folder, word, ".part");
            try {
                try (FileChannel out = FileChannel.open(part, StandardOpenOption.WRITE)) {
                    while (bytes.hasRemaining()) {
                        out.write(bytes);
                    }
                }
                Files.move(part, where(word), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(part);
            }
            return true;
        } catch (final IOException unwritten) {
            return false;
        }
    }
}
