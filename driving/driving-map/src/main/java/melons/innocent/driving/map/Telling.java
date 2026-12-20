package melons.innocent.driving.map;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import melons.innocent.driving.guidance.Guide;
import melons.innocent.driving.guidance.Spot;

import java.util.Locale;
import java.util.Optional;

/** Over the map: what to do next, where one is in words, and what may be asked of the map. On JavaFX's thread. */
final class Telling {

    private static final double METRE = 100;

    private final Label road = label("-fx-font-size: 20; -fx-font-weight: bold;");
    private final Label along = label("-fx-font-size: 13;");
    private final Label next = new Label(" ");
    private final Label ahead = label("-fx-font-size: 14;");
    private final Label hint = label("-fx-font-size: 12; -fx-font-style: italic;");
    private final CheckBox turning = new CheckBox("Turn with me");
    private final CheckBox over = new CheckBox("Keep on top");
    private final Button back = new Button("Back to me");
    private final Button stop = new Button("Stop leading");
    private final VBox led = new VBox(2, next, ahead, stop);
    private final VBox box = new VBox(2);

    Telling() {
        turning.setSelected(true);
        back.setVisible(false);
        final HBox asked = new HBox(12, turning, over, back);
        asked.setPadding(new Insets(6, 0, 0, 0));
        asked.setStyle("-fx-alignment: center-left;");
        next.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #5a2bb0;");
        next.setWrapText(true);
        led.setPadding(new Insets(0, 0, 8, 10));
        led.setStyle("-fx-border-color: transparent transparent transparent #7b3fe4; -fx-border-width: 0 0 0 4;");
        hint.setText("Right-click a road on the map to be led there");
        box.getChildren().addAll(led, road, along, asked, hint);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setStyle("-fx-background-color: white;");
        guided(Optional.empty());
    }

    VBox box() {
        return box;
    }

    /** Whether the map is to turn as one does. */
    CheckBox turning() {
        return turning;
    }

    /** Whether the window is to stay over others. */
    CheckBox over() {
        return over;
    }

    Button back() {
        return back;
    }

    Button stop() {
        return stop;
    }

    /** What one being led is told; nothing, if not led. */
    void guided(final Optional<Guide.Told> told) {
        led.setVisible(told.isPresent());
        led.setManaged(told.isPresent());
        hint.setVisible(told.isEmpty());
        hint.setManaged(told.isEmpty());
        told.ifPresent(now -> {
            next.setText(now.next());
            ahead.setText(now.left() > 0 ? "In " + far(now.ahead()) + "  \u00b7  " + far(now.left()) + " to go" : " ");
        });
    }

    /** One is at {@code here} on the roads; nothing, off them. */
    void told(final Optional<Spot> here) {
        road.setText(here.map(Spot::of).orElse("Off the roads"));
        along.setText(here.map(spot -> String.format(Locale.ROOT, "%s, %s of %s  \u00b7  lane %d  \u00b7  %.0f m up%s",
                spot.section(), far(spot.along()), far(spot.length()), spot.way().in(), spot.up() / METRE, spot.with()
                        ? "" : "  \u00b7  AGAINST THE TRAFFIC")).orElse(" "));
    }

    /** How far, in words: to ten metres, or to a tenth of a kilometre. */
    private String far(final double centimetres) {
        final double metres = centimetres / METRE;
        return metres < 995 ? String.format(Locale.ROOT, "%.0f m", Math.round(metres / 10) * 10.0) : String.format(
                Locale.ROOT, "%.1f km", metres / 1_000);
    }

    private Label label(final String style) {
        final Label label = new Label(" ");
        label.setStyle(style + " -fx-text-fill: #22303c;");
        return label;
    }
}
