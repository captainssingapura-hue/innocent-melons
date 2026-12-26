package melons.innocent.driving.navigator;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import melons.innocent.road.tiles.Roads;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/** The map's window, and what is done to it with the mouse. To be made and used on JavaFX's thread. */
final class MapWindow {

    /** How long one picture of it stands before the next, at least, in billionths of a second. */
    private static final long STANDS = 30_000_000;
    private static final double SCALE = 0.9;
    /** How far under the window's middle the car is, as a share of the window, when the map turns with it. */
    private static final double UNDER = 0.22;
    /** How far off a road a place clicked on the map may be and still be taken as on it, in centimetres. */
    private static final double PICK = 1_500;

    private final Roads roads;
    private final Supplier<Optional<Fix>> car;
    private final Telling telling;
    private final Seated seated;
    private final Led line;
    private final Optional<Place> first;
    private final Canvas canvas = new Canvas();
    private final Stage stage = new Stage();
    private final AtomicReference<Plan> planned = new AtomicReference<>();
    private final AtomicReference<Guide> guide = new AtomicReference<>();
    private RouteDrawn route;
    private MapDrawn map;
    private Optional<String> before = Optional.empty();
    private double scale = SCALE;
    /** Where it is looked at, dragged away from the car; nothing, over the car. */
    private Optional<Looking> away = Optional.empty();
    private double heldX;
    private double heldY;

    MapWindow(final Roads roads, final Supplier<Optional<Fix>> car, final Called called,
              final Seated seated, final Led line, final Optional<Place> first) {
        this.roads = roads;
        this.car = car;
        this.telling = new Telling(called);
        this.seated = seated;
        this.line = line;
        this.first = first;
    }

    /** It opened, its roads being made ready meanwhile on a thread of their own. */
    void shown() {
        Thread.ofPlatform().daemon().name("navigator plan").start(() -> {
            planned.set(new Plan(roads));
            final Guide made = new Guide(roads.layout());
            first.ifPresent(made::to);
            guide.set(made);
        });
        final Pane middle = new Pane(canvas);
        middle.setMinSize(0, 0);
        canvas.widthProperty().bind(middle.widthProperty());
        canvas.heightProperty().bind(middle.heightProperty());
        final BorderPane whole = new BorderPane(middle);
        whole.setTop(telling.box());
        final Label credit = new Label("Map data \u00a9 OpenStreetMap contributors, ODbL");
        credit.setStyle("-fx-font-size: 11; -fx-text-fill: #55606a; -fx-padding: 3 14 3 14;");
        whole.setBottom(credit);
        stage.setTitle("Where the car is");
        stage.setScene(new Scene(whole));
        telling.over().setSelected(seated.placed(stage));
        stage.setAlwaysOnTop(telling.over().isSelected());
        telling.over().setOnAction(set -> stage.setAlwaysOnTop(telling.over().isSelected()));
        telling.back().setOnAction(pressed -> away = Optional.empty());
        telling.stop().setOnAction(pressed -> Optional.ofNullable(guide.get()).ifPresent(Guide::cleared));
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
    void hidden() {
        stage.close();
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

    /** The map drawn as the car is now, if where it is and its roads are known yet. */
    private void drawn() {
        final Plan plan = planned.get();
        final Optional<Fix> fix = car.get();
        if (plan == null || fix.isEmpty() || canvas.getWidth() < 1 || canvas.getHeight() < 1) {
            return;
        }
        if (map == null) {
            map = new MapDrawn(plan);
        }
        final Optional<Spot> spot = map.finder().spot(fix.get(), before);
        before = spot.map(Spot::road);
        telling.told(fix.get(), spot);
        final Guide led = guide.get();
        telling.guided(led == null ? Optional.empty() : led.along(spot));
        if (led != null) {
            line.along(led.route(), led.lane());
        }
        telling.back().setVisible(away.isPresent());
        final GraphicsContext g = canvas.getGraphicsContext2D();
        map.drawn(g, looking(fix.get()), fix.get(), before.orElse(""), (drawing, at) -> {
            if (led != null) {
                route = route == null ? new RouteDrawn(roads.layout()) : route;
                route.drawn(drawing, at, led.route(), led.come(), led.destination());
            }
        });
    }

    /** To be led to the road at a place in the window, so far across it and down, if there is one there. */
    private void picked(final double across, final double down) {
        final Guide led = guide.get();
        if (led == null || map == null) {
            return;
        }
        car.get().ifPresent(fix -> {
            final double[] at = looking(fix).place(across, down);
            map.finder().picked(at[0], at[1], PICK).ifPresent(spot -> led.to(new Place(spot.road(), spot.along())));
        });
    }

    private Looking looking(final Fix fix) {
        if (away.isPresent()) {
            final Looking at = away.get();
            return new Looking(at.x(), at.z(), scale, at.up(), canvas.getWidth(), canvas.getHeight());
        }
        final boolean turned = telling.turning().isSelected();
        final Looking over = new Looking(fix.x(), fix.z(), scale, turned ? fix.yaw() : 0, canvas.getWidth(),
                canvas.getHeight());
        return turned ? over.ahead(UNDER * canvas.getHeight()) : over;
    }

    private void moved() {
        canvas.setOnMousePressed(held -> {
            heldX = held.getX();
            heldY = held.getY();
        });
        canvas.setOnMouseDragged(drag -> car.get().ifPresent(fix -> {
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
        telling.turning().setOnAction(set -> away = Optional.empty());
    }
}
