package melons.innocent.maps.land;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import melons.innocent.grounds.works.Base;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The map of a base in a window of its own, to be looked at and not changed: drag it to move it, scroll to come nearer,
 * point at a spot to be told of it, and click twice to see all of it again. Its land first, asked for its height as
 * whatever walks over it asks; then each of the layers over that, each shown if it is asked for. Under it, if there is
 * one, the profile of a course over it: what is pointed at there is marked on the map.
 *
 * <p>For a run with nobody at it: {@code -Dmap.snapshot=} a file its picture is saved to before it closes, and
 * {@code -Dmap.at=} where it is looked at, metres east and north of the map's middle and points to a metre.
 */
public final class LandMap {

    private static final double METRE = 100;
    private static final double WIDE = 1_440;
    private static final double TALL = 860;
    private static final Color INK = Color.web("#22303c");
    private static final String PANEL = "-fx-background-color: rgba(255,255,255,0.93); -fx-background-radius: 8;";

    private final Base base;
    private final Told told;
    private final String credit;
    private final Canvas canvas = new Canvas();
    private final CheckBox covered = box("What covers it");
    private final CheckBox lit = box("Shading");
    private final CheckBox lined = box("Contours");
    private final Map<Layer, CheckBox> layers = new LinkedHashMap<>();
    private final Label spot = new Label();
    private final Label every = new Label();
    private final Circle marked = new Circle(6, Color.web(Line.INK));
    private final Optional<Profile> profile;
    private Optional<Profile.Stop> pointed = Optional.empty();
    private Looking at;
    private boolean whole = true;
    private double heldX;
    private double heldY;

    /** The map of {@code base}, {@code layers} over its land, a course's profile under it, and whose all that is. */
    public LandMap(final Base base, final List<Layer> layers, final Optional<Profile> profile, final String credit) {
        this.base = base;
        this.told = new Told(base);
        this.profile = profile;
        this.credit = credit;
        layers.forEach(layer -> this.layers.put(layer, box(layer.name())));
    }

    /** Shows it in {@code stage}. */
    public void shown(final Stage stage) {
        final String looked = System.getProperty("map.at", "");
        if (!looked.isEmpty()) {
            final double[] numbers = Arrays.stream(looked.split(",")).mapToDouble(Double::parseDouble).toArray();
            at = new Looking(numbers[0], numbers[1], numbers[2]);
            whole = false;
        }
        marked.setStroke(Color.WHITE);
        marked.setStrokeWidth(2.5);
        marked.setMouseTransparent(true);
        marked.setVisible(false);
        marked.setManaged(false);
        final Pane map = new Pane(canvas, marked);
        // a mark out of sight is not to make the window wider
        final Rectangle sight = new Rectangle();
        sight.widthProperty().bind(map.widthProperty());
        sight.heightProperty().bind(map.heightProperty());
        map.setClip(sight);
        canvas.widthProperty().bind(map.widthProperty());
        canvas.heightProperty().bind(map.heightProperty());
        canvas.widthProperty().addListener((seen, was, now) -> draw());
        canvas.heightProperty().addListener((seen, was, now) -> draw());
        moved();
        final StackPane over = new StackPane(map, beside(), said());
        VBox.setVgrow(over, Priority.ALWAYS);
        final VBox all = new VBox(over);
        profile.ifPresent(one -> all.getChildren().add(new ProfileView(one, stop -> {
            pointed = stop;
            mark();
        })));
        stage.setTitle(base.title());
        stage.setScene(new Scene(all, WIDE, TALL));
        stage.show();
        final String snapshot = System.getProperty("map.snapshot", "");
        if (!snapshot.isEmpty()) {
            final PauseTransition settled = new PauseTransition(Duration.seconds(1));
            settled.setOnFinished(done -> {
                saved(all.snapshot(null, null), new File(snapshot));
                Platform.exit();
            });
            settled.play();
        }
    }

    private void draw() {
        final double wide = canvas.getWidth();
        final double tall = canvas.getHeight();
        if (!(wide > 0 && tall > 0)) {
            return;
        }
        if (whole) {
            at = new Looking(base.natural().side() / METRE, base.natural().deep() / METRE, wide, tall);
        }
        final double fine = canvas.getScene().getWindow() == null ? 1 : canvas.getScene().getWindow().getOutputScaleX();
        final Seen seen = new Seen(base.natural(), base.called().datum(), at, (int) (wide * fine), (int) (tall * fine),
                fine);
        final Contours contours = new Contours(at.scale());
        final int[] pixels = new Painted(covered.isSelected(), lit.isSelected(), lined.isSelected()).of(seen, contours,
                fine);
        final WritableImage picture = new WritableImage(seen.wide(), seen.tall());
        picture.getPixelWriter().setPixels(0, 0, seen.wide(), seen.tall(), PixelFormat.getIntArgbPreInstance(), pixels,
                0, seen.wide());
        final GraphicsContext g = canvas.getGraphicsContext2D();
        g.drawImage(picture, 0, 0, wide, tall);
        final Sheet sheet = new Sheet(g, at, wide, tall);
        scale(sheet, tall);
        layers.forEach((layer, shown) -> {
            if (shown.isSelected()) {
                layer.draw(sheet);
            }
        });
        if (lined.isSelected()) {
            new ContourHeights(seen, contours, fine).draw(sheet);
        }
        every.setText("Contours every " + contours.every() + " m");
        mark();
    }

    private void mark() {
        marked.setVisible(pointed.isPresent());
        pointed.ifPresent(stop -> {
            marked.setCenterX(at.across(stop.at().x(), canvas.getWidth()));
            marked.setCenterY(at.down(stop.at().z(), canvas.getHeight()));
        });
    }

    private void scale(final Sheet sheet, final double tall) {
        double metres = 10_000;
        while (metres * at.scale() > 220) {
            metres /= 10;
        }
        metres *= metres * 5 * at.scale() < 220 ? 5 : 1;
        final double y = tall - 36;
        final double along = metres * at.scale();
        sheet.on().setStroke(INK);
        sheet.on().setLineWidth(2.5);
        sheet.on().strokeLine(20, y, 20 + along, y);
        sheet.write(metres >= 1_000 ? String.format("%.0f km", metres / 1_000) : String.format("%.0f m", metres), 20
                + along / 2, y - 11, 0, 12, true, INK);
    }

    /** What may be shown. */
    private VBox beside() {
        final Label title = new Label(base.title());
        title.setStyle("-fx-font-family: 'Microsoft YaHei'; -fx-font-weight: bold; -fx-font-size: 13;");
        final VBox beside = new VBox(7, title, covered, lit, lined);
        beside.getChildren().addAll(layers.values());
        beside.getChildren().add(every);
        beside.setPadding(new Insets(12, 14, 12, 14));
        beside.setStyle(PANEL);
        beside.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        StackPane.setAlignment(beside, Pos.TOP_RIGHT);
        StackPane.setMargin(beside, new Insets(14));
        return beside;
    }

    /** What is said of the spot pointed at, and whose what is shown is. */
    private VBox said() {
        spot.setStyle("-fx-background-color: #22303c; -fx-text-fill: white; -fx-padding: 7 11 7 11;"
                + " -fx-background-radius: 6; -fx-font-size: 13;");
        spot.setVisible(false);
        final Label whose = new Label(credit);
        whose.setStyle("-fx-font-size: 10; -fx-text-fill: #39434c; -fx-background-color: rgba(255,255,255,0.7);"
                + " -fx-padding: 1 5 1 5;");
        final VBox said = new VBox(6, spot, whose);
        said.setAlignment(Pos.BOTTOM_CENTER);
        said.setMouseTransparent(true);
        StackPane.setMargin(said, new Insets(0, 0, 6, 0));
        return said;
    }

    private void moved() {
        canvas.setOnMousePressed(held -> {
            heldX = held.getX();
            heldY = held.getY();
        });
        canvas.setOnMouseDragged(drag -> {
            looked(at.dragged(drag.getX() - heldX, drag.getY() - heldY));
            heldX = drag.getX();
            heldY = drag.getY();
        });
        canvas.setOnScroll(scroll -> looked(at.nearer(Math.pow(1.0025, scroll.getDeltaY()), scroll.getX()
                - canvas.getWidth() / 2, scroll.getY() - canvas.getHeight() / 2)));
        canvas.setOnMouseClicked(click -> {
            if (click.getClickCount() == 2) {
                whole = true;
                draw();
            }
        });
        canvas.setOnMouseMoved(over -> {
            final String said = told.of(at.east(over.getX(), canvas.getWidth()), at.north(over.getY(),
                    canvas.getHeight())).orElse("");
            spot.setText(said);
            spot.setVisible(!said.isEmpty());
        });
    }

    private void looked(final Looking now) {
        at = now;
        whole = false;
        draw();
    }

    private CheckBox box(final String said) {
        final CheckBox box = new CheckBox(said);
        box.setSelected(true);
        box.setOnAction(set -> draw());
        return box;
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
