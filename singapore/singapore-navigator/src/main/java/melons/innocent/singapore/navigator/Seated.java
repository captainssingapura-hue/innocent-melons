package melons.innocent.singapore.navigator;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Where the map's window stands, kept from run to run in a small file of text in the folder {@code .innocent-melons}
 * of whoever runs it, beside where the benches keep theirs. With nothing kept, or where no screen is any more: at the
 * right of the second screen, or of the only one.
 *
 * @param file where it is kept; nothing, to keep and read nothing
 */
record Seated(Optional<Path> file) {

    private static final double WIDE = 520;
    private static final double TALL = 720;
    private static final double IN = 30;

    /** Kept in the usual place. */
    Seated() {
        this(Optional.of(Path.of(System.getProperty("user.home"), ".innocent-melons", "navigator.window")));
    }

    /** {@code stage} put where it goes, before it is shown; whether it was kept over other windows. */
    boolean placed(final Stage stage) {
        final Properties kept = kept();
        final Screen on = Screen.getScreens().stream().filter(screen -> !screen.equals(Screen.getPrimary())).findFirst()
                .orElse(Screen.getPrimary());
        final Rectangle2D room = on.getVisualBounds();
        stage.setWidth(said(kept, "width", WIDE));
        stage.setHeight(said(kept, "height", Math.min(TALL, room.getHeight() - 2 * IN)));
        double x = said(kept, "x", Double.NaN);
        double y = said(kept, "y", Double.NaN);
        if (Screen.getScreensForRectangle(x + IN, y, IN, IN).isEmpty()) {
            x = room.getMaxX() - stage.getWidth() - IN;
            y = room.getMinY() + IN;
        }
        stage.setX(x);
        stage.setY(y);
        // on the only screen it would be behind what is driven
        return Boolean.parseBoolean(kept.getProperty("over", String.valueOf(Screen.getScreens().size() == 1)));
    }

    /** Where {@code stage} stands kept, for the next run. */
    void keep(final Stage stage) {
        if (file.isEmpty() || stage.isIconified() || stage.isMaximized()) {
            return;
        }
        final Properties kept = new Properties();
        kept.setProperty("x", String.valueOf(stage.getX()));
        kept.setProperty("y", String.valueOf(stage.getY()));
        kept.setProperty("width", String.valueOf(stage.getWidth()));
        kept.setProperty("height", String.valueOf(stage.getHeight()));
        kept.setProperty("over", String.valueOf(stage.isAlwaysOnTop()));
        try {
            Files.createDirectories(file.get().toAbsolutePath().getParent());
            try (Writer to = Files.newBufferedWriter(file.get())) {
                kept.store(to, null);
            }
        } catch (final IOException unwritten) {
            // it stands the usual way next time
        }
    }

    private Properties kept() {
        final Properties kept = new Properties();
        if (file.isPresent() && Files.isRegularFile(file.get())) {
            try (Reader from = Files.newBufferedReader(file.get())) {
                kept.load(from);
            } catch (final IOException | IllegalArgumentException unread) {
                kept.clear();
            }
        }
        return kept;
    }

    private double said(final Properties kept, final String name, final double unless) {
        try {
            return Double.parseDouble(kept.getProperty(name, String.valueOf(unless)));
        } catch (final NumberFormatException unread) {
            return unless;
        }
    }
}
