package melons.innocent.singapore.navigator;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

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
        box.getChildren().add(asked);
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

    private Label label(final String style) {
        final Label label = new Label(" ");
        label.setStyle(style + " -fx-text-fill: #22303c;");
        return label;
    }
}
