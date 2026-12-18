package melons.innocent.road.map;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

/**
 * A map of roads in a window of its own, to be looked at and not changed: drag it to move it, scroll to come nearer,
 * point at a road to be told of it, and click twice to see all of it again.
 *
 * <p>For a run with nobody at it: {@code -Dmap.snapshot=} a file its picture is saved to before it closes,
 * {@code -Dmap.at=} where it is looked at, metres east and north of the map's middle and points to a metre;
 * {@code -Dmap.plain=true} its roads in their own colours to begin with, and {@code -Dmap.all=true} all of it shown.
 */
public final class RoadMap {

    private static final double WIDE = 1_280;
    private static final double TALL = 800;
    /** How near a road must be to be pointed at, in points. */
    private static final double NEAR = 12;

    private final Chart chart;
    private final Canvas canvas = new Canvas();
    private final MapView view;
    private final Label pointed = new Label();
    private final CheckBox real = box("The real roads' lines", true);
    private final CheckBox slips = box("Slip roads", true);
    private final CheckBox streets = box("Streets", true);
    private final CheckBox near = box("How near to the real ones", !Boolean.getBoolean("map.plain"));
    private final CheckBox wrong = box("Off the common standard", false);
    private final CheckBox meets = box("Where roads fork, and ways through", false);
    private Looking at;
    private double heldX;
    private double heldY;

    /** A map of {@code charted}. */
    public RoadMap(final Charted charted) {
        this.chart = new Chart(charted);
        this.view = new MapView(canvas, chart);
        this.at = looking(System.getProperty("map.at", ""));
    }

    /** Shows it in {@code stage}. */
    public void shown(final Stage stage) {
        final Pane map = new Pane(canvas);
        canvas.widthProperty().bind(map.widthProperty());
        canvas.heightProperty().bind(map.heightProperty());
        canvas.widthProperty().addListener((seen, was, now) -> draw());
        canvas.heightProperty().addListener((seen, was, now) -> draw());
        List.of(real, slips, streets, near, wrong, meets).forEach(box -> box.setOnAction(set -> draw()));
        final StackPane whole = new StackPane(map, beside(), said());
        moved();
        stage.setTitle(chart.of().title());
        stage.setScene(new Scene(whole, WIDE, TALL));
        stage.show();
        final String snapshot = System.getProperty("map.snapshot", "");
        if (!snapshot.isEmpty()) {
            final PauseTransition settled = new PauseTransition(Duration.seconds(1));
            settled.setOnFinished(done -> {
                saved(whole.snapshot(null, null), new File(snapshot));
                Platform.exit();
            });
            settled.play();
        }
    }

    /** What may be shown, and what the colours mean. */
    private VBox beside() {
        final VBox beside = new VBox(7, title(chart.of().title()), real, slips, streets, near, wrong, meets,
                title("Off the real line by"));
        for (int k = 0; k < MapView.COLOURS.size(); k++) {
            final Rectangle colour = new Rectangle(26, 6, MapView.COLOURS.get(k));
            final String said = k == 0 ? "up to 1 m" : k < MapView.NEAR.length
                    ? String.format("%.0f to %.0f m", MapView.NEAR[k - 1], MapView.NEAR[k])
                    : String.format("over %.0f m", MapView.NEAR[k - 1]);
            final HBox row = new HBox(8, colour, new Label(said));
            row.setAlignment(Pos.CENTER_LEFT);
            beside.getChildren().add(row);
        }
        // there may be none
        streets.setManaged(chart.roads().stream().anyMatch(Drawn::street));
        streets.setVisible(streets.isManaged());
        beside.setPadding(new Insets(12, 14, 12, 14));
        beside.setStyle("-fx-background-color: rgba(255,255,255,0.93); -fx-background-radius: 8;");
        beside.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        StackPane.setAlignment(beside, Pos.TOP_RIGHT);
        StackPane.setMargin(beside, new Insets(14));
        return beside;
    }

    /** What is said of the road pointed at, and whose map it was made from. */
    private VBox said() {
        pointed.setStyle("-fx-background-color: #22303c; -fx-text-fill: white; -fx-padding: 7 11 7 11;"
                + " -fx-background-radius: 6; -fx-font-size: 13;");
        pointed.setVisible(false);
        final Label credit = new Label("Map data \u00a9 OpenStreetMap contributors, ODbL");
        credit.setStyle("-fx-font-size: 11; -fx-text-fill: #55606a;");
        final VBox said = new VBox(6, pointed, credit);
        said.setAlignment(Pos.BOTTOM_CENTER);
        said.setMouseTransparent(true);
        StackPane.setMargin(said, new Insets(0, 0, 8, 0));
        return said;
    }

    private void moved() {
        canvas.setOnMousePressed(held -> {
            heldX = held.getX();
            heldY = held.getY();
        });
        canvas.setOnMouseDragged(drag -> {
            at = at.dragged(drag.getX() - heldX, drag.getY() - heldY);
            heldX = drag.getX();
            heldY = drag.getY();
            draw();
        });
        canvas.setOnScroll(scroll -> {
            at = at.nearer(Math.pow(1.0025, scroll.getDeltaY()), scroll.getX() - canvas.getWidth() / 2,
                    scroll.getY() - canvas.getHeight() / 2);
            draw();
        });
        canvas.setOnMouseClicked(click -> {
            if (click.getClickCount() == 2) {
                at = chart.of().whole();
                draw();
            }
        });
        canvas.setOnMouseMoved(over -> {
            final String said = new Pointed(chart).said(at.x() + (over.getX() - canvas.getWidth() / 2) / at.scale(),
                    at.z() - (over.getY() - canvas.getHeight() / 2) / at.scale(), NEAR / at.scale(), shown());
            pointed.setText(said);
            pointed.setVisible(!said.isEmpty());
        });
    }

    private void draw() {
        if (canvas.getWidth() > 0 && canvas.getHeight() > 0) {
            view.draw(at, shown());
        }
    }

    private Shown shown() {
        return new Shown(real.isSelected(), slips.isSelected(), streets.isSelected(), near.isSelected(),
                wrong.isSelected(), meets.isSelected());
    }

    private Looking looking(final String said) {
        if (said.isEmpty()) {
            return chart.of().whole();
        }
        final double[] numbers = Arrays.stream(said.split(",")).mapToDouble(Double::parseDouble).toArray();
        return new Looking(numbers[0], numbers[1], numbers[2]);
    }

    private CheckBox box(final String said, final boolean set) {
        final CheckBox box = new CheckBox(said);
        box.setSelected(set || Boolean.getBoolean("map.all"));
        return box;
    }

    private Label title(final String said) {
        final Label title = new Label(said);
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        return title;
    }

    private void saved(final WritableImage picture, final File file) {
        final int wide = (int) picture.getWidth();
        final int tall = (int) picture.getHeight();
        final BufferedImage image = new BufferedImage(wide, tall, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < tall; y++) {
            for (int x = 0; x < wide; x++) {
                image.setRGB(x, y, picture.getPixelReader().getArgb(x, y));
            }
        }
        try {
            ImageIO.write(image, "png", file);
        } catch (final IOException unwritten) {
            throw new UncheckedIOException(unwritten);
        }
    }
}
