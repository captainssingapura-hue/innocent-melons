package melons.innocent.driving.navigator;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.Optional;

/** Beside the map: where the car is, in words, and what may be asked of the map. To be used on JavaFX's thread. */
final class Telling {

    private final Called called;
    private final Label road = label("-fx-font-size: 22; -fx-font-weight: bold;");
    private final Label going = label("-fx-font-size: 13;");
    private final Label along = label("-fx-font-size: 14; -fx-font-weight: bold;");
    private final Label lying = label("-fx-font-size: 13;");
    private final Label moving = label("-fx-font-size: 13;");
    private final CheckBox turning = new CheckBox("Turn with the car");
    private final CheckBox over = new CheckBox("Keep on top");
    private final Button back = new Button("Back to the car");
    private final Button copy = new Button("Copy this place");
    private final Label next = new Label(" ");
    private final Label ahead = label("-fx-font-size: 14;");
    private final Label hint = label("-fx-font-size: 12; -fx-font-style: italic;");
    private final Button stop = new Button("Stop leading");
    private final VBox led = new VBox(2, next, ahead, stop);
    private final VBox box = new VBox(2, road, going, along, lying, moving);
    private Optional<Spot> spot = Optional.empty();

    Telling(final Called called) {
        this.called = called;
        turning.setSelected(true);
        back.setVisible(false);
        copy.setOnAction(pressed -> spot.ifPresent(here -> {
            final ClipboardContent content = new ClipboardContent();
            content.putString(called.told(here));
            Clipboard.getSystemClipboard().setContent(content);
        }));
        final HBox asked = new HBox(12, turning, over, copy, back);
        asked.setPadding(new Insets(8, 0, 0, 0));
        asked.setStyle("-fx-alignment: center-left;");
        box.getChildren().addAll(asked, hint);
        next.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #5a2bb0;");
        led.setPadding(new Insets(0, 0, 8, 10));
        led.setStyle("-fx-border-color: transparent transparent transparent #7b3fe4; -fx-border-width: 0 0 0 4;");
        box.getChildren().addFirst(led);
        hint.setText("Right-click a road on the map to be led there");
        guided(Optional.empty());
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setStyle("-fx-background-color: white;");
        road.setText("Finding the car");
    }

    VBox box() {
        return box;
    }

    /** Whether the map is to turn as the car does. */
    CheckBox turning() {
        return turning;
    }

    /** Whether the window is to stay over others. */
    CheckBox over() {
        return over;
    }

    /** To go back to the car, the map having been dragged away from it. */
    Button back() {
        return back;
    }

    /** To stop being led. */
    Button stop() {
        return stop;
    }

    /** What a driver being led is told; nothing, if not led. */
    void guided(final Optional<Guide.Told> told) {
        led.setVisible(told.isPresent());
        led.setManaged(told.isPresent());
        hint.setVisible(told.isEmpty());
        hint.setManaged(told.isEmpty());
        told.ifPresent(now -> {
            next.setText(now.next());
            ahead.setText(now.left() > 0 ? "In " + far(now.ahead()) + "  \u00b7  " + far(now.left()) + ", "
                    + minutes(now.time()) + " to go" : " ");
        });
    }

    /** The car is at {@code fix}, which is at {@code here} on the roads. */
    void told(final Fix fix, final Optional<Spot> here) {
        spot = here;
        road.setText(here.map(Spot::road).orElse("Off the roads"));
        going.setText(here.map(Spot::road).map(called::going).orElse(" "));
        along.setText(here.map(called::along).orElse(" "));
        lying.setText(here.map(called::lying).orElse(" "));
        moving.setText(called.moving(fix));
        copy.setDisable(here.isEmpty());
    }

    /** How far, in words: to ten metres, or to a tenth of a kilometre. */
    private String far(final double centimetres) {
        final double metres = centimetres / 100;
        return metres < 1_000 ? String.format(Locale.ROOT, "%.0f m", Math.round(metres / 10) * 10.0)
                : String.format(Locale.ROOT, "%.1f km", metres / 1_000);
    }

    /** How long, in whole minutes, or under one. */
    private String minutes(final double seconds) {
        return seconds < 60 ? "under a minute" : String.format(Locale.ROOT, "%.0f min", Math.ceil(seconds / 60));
    }

    private Label label(final String style) {
        final Label label = new Label(" ");
        label.setStyle(style + " -fx-text-fill: #22303c;");
        return label;
    }
}
