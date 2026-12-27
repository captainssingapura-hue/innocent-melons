package melons.innocent.workspace.view;

import melons.innocent.workspace.model.Layout;
import melons.innocent.workspace.model.Written;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Where the layout of one kind of console is kept between runs: a small file of text. One that is not there, or cannot
 * be read as a layout, is as nothing kept.
 *
 * @param file the file; nothing, to keep and read nothing
 */
public record Kept(Optional<Path> file) {

    /**
     * The layout of the kind of console called {@code kind}, in the folder {@code .innocent-melons} of whoever runs it,
     * beside where the windows' own places are kept; or nowhere, where {@code -Dbench.spread=none} says to keep nothing.
     */
    public Kept(final String kind) {
        this("none".equals(System.getProperty("bench.spread", "")) ? Optional.empty() : Optional.of(Path.of(System
                .getProperty("user.home"), ".innocent-melons", kind + ".layout")));
    }

    /** The layout kept, where there is one. */
    public Optional<Layout> layout() {
        try {
            return file.isPresent() && Files.isRegularFile(file.get()) ? new Written(Files.readAllLines(file.get()))
                    .layout() : Optional.empty();
        } catch (final IOException unread) {
            return Optional.empty();
        }
    }

    /** {@code layout} kept from now on: whether it could be. */
    public boolean keep(final Layout layout) {
        try {
            if (file.isEmpty()) {
                return false;
            }
            Files.createDirectories(file.get().toAbsolutePath().getParent());
            Files.write(file.get(), new Written(layout).lines());
            return true;
        } catch (final IOException unwritten) {
            return false;
        }
    }

    /** Nothing kept from now on: whether that could be done. */
    public boolean forget() {
        try {
            if (file.isPresent()) {
                Files.deleteIfExists(file.get());
            }
            return true;
        } catch (final IOException undeleted) {
            return false;
        }
    }
}
