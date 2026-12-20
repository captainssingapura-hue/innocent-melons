package melons.innocent.driving.map;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.driving.guidance.Guide;
import melons.innocent.driving.guidance.Spot;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Routes;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A window with a map of roads, any there is, and whoever goes about on them in its middle: the map going by under
 * them, the section they are on in its own colour, and in words which road that is. The wheel brings it nearer and
 * takes it further off, dragging it looks elsewhere, and clicking it twice goes back. Clicking a road with the right
 * button leads there. It may be made on any thread; shown and hidden on JavaFX's.
 */
public final class MapWindow {

    /** How long one picture of it stands before the next, at least, in billionths of a second. */
    private static final long STANDS = 30_000_000;
    private static final double SCALE = 0.9;
    /** How far under the window's middle one is, as a share of the window, when the map turns. */
    private static final double UNDER = 0.22;
    /** How near a road a click is to be, in points. */
    private static final double PICK = 14;
    private static final double METRE = 100;

    private final MapWorks map;
    private final String title;
    private final Supplier<Optional<Fix>> who;
    private final Consumer<Optional<Routes.Place>> chosen;
    private final AtomicReference<Ready> ready = new AtomicReference<>();
    private Canvas canvas;
    private Telling telling;
    private Stage stage;
    private Pictured pictured;
    private double scale = SCALE;
    /** Where it is looked at, dragged away; nothing, over whoever goes about. */
    private Optional<Looking> away = Optional.empty();
    private double heldX;
    private double heldY;

    /** What takes a while to make, and is made meanwhile. */
    private record Ready(Shapes shapes, Guide guide) {
    }

    /** Of {@code map}, whoever goes about on it being where {@code who} says, which is asked on JavaFX's thread. */
    public MapWindow(final MapWorks map, final String title, final Supplier<Optional<Fix>> who) {
        this(map, title, who, place -> { });
    }

    /** The same, {@code chosen} being told each place that is chosen to be led to; and nothing, to be led no more. */
    public MapWindow(final MapWorks map, final String title, final Supplier<Optional<Fix>> who,
                     final Consumer<Optional<Routes.Place>> chosen) {
        this.map = map;
        this.title = title;
        this.who = who;
        this.chosen = chosen;
    }

    /** It opened, its roads being made ready meanwhile on a thread of their own. */
    public void shown() {
        Thread.ofPlatform().daemon().name("road map").start(() -> ready.set(new Ready(new Shapes(map), new Guide(
                map))));
        canvas = new Canvas();
        telling = new Telling();
        stage = new Stage();
        final Pane middle = new Pane(canvas);
        middle.setMinSize(0, 0);
        canvas.widthProperty().bind(middle.widthProperty());
        canvas.heightProperty().bind(middle.heightProperty());
        final BorderPane whole = new BorderPane(middle);
        whole.setTop(telling.box());
        stage.setTitle(title);
        stage.setScene(new Scene(whole));
        final Seated seated = new Seated();
        telling.over().setSelected(seated.placed(stage));
        stage.setAlwaysOnTop(telling.over().isSelected());
        telling.over().setOnAction(set -> stage.setAlwaysOnTop(telling.over().isSelected()));
        telling.back().setOnAction(pressed -> away = Optional.empty());
        telling.turning().setOnAction(set -> away = Optional.empty());
        telling.stop().setOnAction(pressed -> Optional.ofNullable(ready.get()).ifPresent(is -> {
            is.guide().cleared();
            chosen.accept(Optional.empty());
        }));
        moved();
        final AnimationTimer timer = timer();
        stage.setOnHiding(closing -> {
            seated.keep(stage);
            timer.stop();
        });
        stage.show();
        timer.start();
    }

    /** It closed, if it is open still. */
    public void hidden() {
        if (stage != null) {
            stage.close();
        }
    }

    private AnimationTimer timer() {
        return new AnimationTimer() {

            private long last;

            @Override
            public void handle(final long now) {
                if (now - last >= STANDS) {
                    last = now;
                    drawn();
                }
            }
        };
    }

    /** The map drawn as it is now, if where whoever goes about is, and the roads, are known yet. */
    private void drawn() {
        final Ready is = ready.get();
        final Optional<Fix> fix = who.get();
        if (is == null || fix.isEmpty() || canvas.getWidth() < 1 || canvas.getHeight() < 1) {
            return;
        }
        if (pictured == null) {
            pictured = new Pictured(map, is.shapes());
        }
        final Optional<Spot> spot = is.guide().spot(fix.get());
        telling.told(spot);
        telling.guided(is.guide().along(fix.get()));
        telling.back().setVisible(away.isPresent());
        pictured.drawn(canvas.getGraphicsContext2D(), looking(fix.get()), fix.get(), spot.map(Spot::section).orElse(""),
                is.guide());
    }

    /** To be led to the road at a place in the window, if there is one there. */
    private void picked(final double across, final double down) {
        final Ready is = ready.get();
        if (is == null) {
            return;
        }
        who.get().flatMap(fix -> {
            final Looking at = looking(fix);
            final double[] place = at.place(across, down);
            return is.guide().picked(place[0], place[1], PICK / at.scale() * METRE);
        }).map(spot -> new Routes.Place(spot.section(), spot.way().comes(), Optional.of(spot.way().goes()), spot
                .along())).ifPresent(place -> {
                    is.guide().to(place);
                    chosen.accept(Optional.of(place));
                });
    }

    private Looking looking(final Fix fix) {
        if (away.isPresent()) {
            final Looking at = away.get();
            return new Looking(at.x(), at.z(), scale, at.up(), canvas.getWidth(), canvas.getHeight());
        }
        final boolean turned = telling.turning().isSelected();
        final Looking over = new Looking(fix.x(), fix.z(), scale, turned ? fix.yaw() : 0, canvas.getWidth(), canvas
                .getHeight());
        return turned ? over.ahead(UNDER * canvas.getHeight()) : over;
    }

    private void moved() {
        canvas.setOnMousePressed(held -> {
            heldX = held.getX();
            heldY = held.getY();
        });
        canvas.setOnMouseDragged(drag -> who.get().ifPresent(fix -> {
            away = Optional.of(looking(fix).dragged(drag.getX() - heldX, drag.getY() - heldY));
            heldX = drag.getX();
            heldY = drag.getY();
        }));
        canvas.setOnScroll(scroll -> scale = new Looking(0, 0, scale, 0, 1, 1).nearer(Math.pow(1.0025, scroll
                .getDeltaY())).scale());
        canvas.setOnMouseClicked(click -> {
            if (click.getButton() == MouseButton.SECONDARY) {
                picked(click.getX(), click.getY());
            } else if (click.getClickCount() == 2) {
                away = Optional.empty();
            }
        });
    }
}
