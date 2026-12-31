package melons.innocent.grounds.kept;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.stream.Stream;

/** Grids as files of one folder, each called by its fingerprint. */
record GridFolder(Path folder) implements Grids {

    private static final String KIND = ".grid";

    @Override
    public String put(final byte[] bytes) {
        final String fingerprint = new Fingerprint().of(bytes);
        try {
            final Path part = Files.createTempFile(folder, "grid", ".part");
            Files.write(part, bytes);
            Files.move(part, file(fingerprint), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return fingerprint;
        } catch (final IOException failed) {
            throw new UncheckedIOException("a grid could not be written into " + folder, failed);
        }
    }

    @Override
    public byte[] of(final String fingerprint, final int length) {
        if (!new Fingerprint().isOne(fingerprint)) {
            throw new IllegalArgumentException("no grid is called " + fingerprint);
        }
        final Path file = file(fingerprint);
        try {
            if (!Files.isRegularFile(file) || Files.size(file) != length) {
                throw new IllegalArgumentException(file + " is not there, or not " + length + " long");
            }
            final byte[] bytes = Files.readAllBytes(file);
            if (!new Fingerprint().of(bytes).equals(fingerprint)) {
                throw new IllegalArgumentException(file + " is not what was written");
            }
            return bytes;
        } catch (final IOException failed) {
            throw new UncheckedIOException(file + " could not be read", failed);
        }
    }

    /** Takes away the grids that nothing speaks of any more: none but files called by a fingerprint. */
    void keepOnly(final Set<String> fingerprints) {
        try (Stream<Path> files = Files.list(folder)) {
            for (final Path file : files.toList()) {
                final String name = file.getFileName().toString();
                if (name.endsWith(KIND)) {
                    final String called = name.substring(0, name.length() - KIND.length());
                    if (new Fingerprint().isOne(called) && !fingerprints.contains(called)) {
                        Files.delete(file);
                    }
                }
            }
        } catch (final IOException failed) {
            throw new UncheckedIOException("old grids could not be taken out of " + folder, failed);
        }
    }

    private Path file(final String fingerprint) {
        return folder.resolve(fingerprint + KIND);
    }
}
