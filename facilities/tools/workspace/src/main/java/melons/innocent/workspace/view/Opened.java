package melons.innocent.workspace.view;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import melons.innocent.workspace.model.Room;
import melons.innocent.workspace.model.Stand;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** One window of a workspace, open, and the room it shows. */
final class Opened {

    private final Stage stage;
    private final BorderPane within;
    /** What follows its tabs' names in its title; nothing for the main window, whose title is its own. */
    private final Optional<String> title;
    /** The room it shows; nothing, before it shows any and while it is being given another. */
    private Room room;

    /** The main window, which is whoever made it's, its room in the middle of {@code within}. */
    Opened(final Stage stage, final BorderPane within) {
        this(stage, within, Optional.empty());
    }

    private Opened(final Stage stage, final BorderPane within, final Optional<String> title) {
        this.stage = stage;
        this.within = within;
        this.title = title;
    }

    /**
     * One of its own, called by its tabs and then {@code title}, at {@code stand}, or by {@code main} where no screen
     * is there now.
     */
    Opened(final Stage main, final String title, final Stand stand) {
        this(new Stage(), new BorderPane(), Optional.of(title));
        final boolean seen = !Screen.getScreensForRectangle(stand.x(), stand.y(), stand.width(), stand.height())
                .isEmpty();
        stage.setScene(new Scene(within));
        stage.getScene().getStylesheets().setAll(main.getScene().getStylesheets());
        stage.setX(seen ? stand.x() : main.getX());
        stage.setY(seen ? stand.y() : main.getY());
        sized(stand);
        stage.show();
        // and again on its own screen: its frame is measured before for the first one's scale
        Platform.runLater(() -> sized(stand));
    }

    private void sized(final Stand stand) {
        stage.setWidth(stand.width());
        stage.setHeight(stand.height());
    }

    /** Where it stands now. */
    Stand stand() {
        return new Stand((int) Math.round(stage.getX()), (int) Math.round(stage.getY()), Math.max(1, (int) Math.round(
                stage.getWidth())), Math.max(1, (int) Math.round(stage.getHeight())));
    }

    /** What closing it at its corner does, in place of closing it. */
    void closing(final Runnable done) {
        stage.setOnCloseRequest(asked -> {
            asked.consume();
            done.run();
        });
    }

    /** Its tabs taken out of it, unless it shows {@code next} already. */
    void emptied(final Room next) {
        if (!next.equals(room)) {
            emptied(within.getCenter());
            within.setCenter(null);
            room = null;
        }
    }

    private void emptied(final Node node) {
        if (node instanceof SplitPane split) {
            split.getItems().forEach(this::emptied);
        } else if (node instanceof TabPane pane) {
            pane.getTabs().clear();
        }
    }

    /** It showing {@code next}, its tabs those {@code tabs} has, unless it does already. */
    void filled(final Room next, final Function<String, Tab> tabs, final Drawn.Told told) {
        if (!next.equals(room)) {
            within.setCenter(new Drawn(tabs, told).node(next));
            shows(next);
        }
    }

    /** It has come to show {@code now} by what was done in it. */
    void shows(final Room now) {
        room = now;
        title.ifPresent(own -> stage.setTitle(now.panes().stream().flatMap(pane -> pane.tabs().stream()).collect(
                Collectors.joining(", ")) + " - " + own));
    }

    void close() {
        emptied(within.getCenter());
        stage.close();
    }
}
