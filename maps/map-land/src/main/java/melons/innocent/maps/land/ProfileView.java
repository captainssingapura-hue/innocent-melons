package melons.innocent.maps.land;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * A profile drawn: how far along goes across, how high over the sea goes up, and up is drawn larger than across by as
 * much as is written over it. What is planned along the same course, if anything is, is drawn over it. What is pointed
 * at along it is told of, there and to whoever else asks.
 */
final class ProfileView extends Pane {

    private static final double TALL = 210;
    /** How tall it is with a plan on it, which has more to write. */
    private static final double PLANNED = 310;
    private static final double RUNG = 200;
    /** How far from the heights it is read against the middle of a name is at least. */
    private static final double ROOM = 18;
    private static final double THOUSAND = 1_000;
    /** How deep a dip is to be for its height to be written, and over how many metres a slope is told. */
    private static final double DEEP = 150;
    private static final double OVER = 200;
    /** How far down what its colours stand for is said. */
    private static final double UNDER = 36;
    private static final Color INK = Color.web("#22303c");
    private static final Color QUIET = Color.web("#5d6973");

    private final Profile profile;
    private final Consumer<Optional<Profile.Stop>> pointed;
    private final Canvas canvas = new Canvas();
    private final Optional<PlanDrawn> plan;
    private final double tall;
    private Optional<Profile.Stop> at = Optional.empty();

    ProfileView(final Profile profile, final Optional<Plan> plan, final Consumer<Optional<Profile.Stop>> pointed) {
        this.profile = profile;
        this.pointed = pointed;
        this.plan = plan.map(one -> new PlanDrawn(one, profile));
        this.tall = plan.isPresent() ? PLANNED : TALL;
        getChildren().add(canvas);
        setMinHeight(tall);
        setPrefHeight(tall);
        setMaxHeight(tall);
        setStyle("-fx-background-color: white; -fx-border-color: #d5d8da transparent transparent transparent;");
        canvas.widthProperty().bind(widthProperty());
        canvas.setHeight(tall);
        canvas.widthProperty().addListener((seen, was, now) -> draw());
        canvas.setOnMouseMoved(over -> point(Optional.of(profile.at(scaled().gone(over.getX())))));
        canvas.setOnMouseExited(left -> point(Optional.empty()));
    }

    private void point(final Optional<Profile.Stop> stop) {
        at = stop;
        draw();
        pointed.accept(stop);
    }

    private Scaled scaled() {
        return new Scaled(profile.length(), RUNG * Math.floor(profile.lowest().metres() / RUNG), RUNG * Math.ceil(
                profile.highest().metres() / RUNG), canvas.getWidth(), tall);
    }

    private void draw() {
        final double wide = canvas.getWidth();
        if (wide <= Scaled.LEFT + Scaled.RIGHT) {
            return;
        }
        final GraphicsContext g = canvas.getGraphicsContext2D();
        final Scaled scaled = scaled();
        g.clearRect(0, 0, wide, tall);
        ruled(g, scaled);
        land(g, scaled);
        plan.ifPresent(one -> one.lined(g, scaled));
        final Lettering words = new Lettering(g, wide, tall);
        at.ifPresentOrElse(stop -> told(g, scaled, stop), () -> headed(g, scaled));
        profile.passed().stream().sorted(Comparator.comparingDouble(one -> -one.stop().metres())).forEach(one ->
                words.write(one.name(), Math.max(scaled.across(one.stop().gone()), Scaled.LEFT + ROOM), scaled.down(
                        one.stop().metres()) - 12, 0, 12, true, INK));
        plan.ifPresent(one -> one.written(words, scaled));
        profile.dips(DEEP).stream().sorted(Comparator.comparingDouble(Profile.Stop::metres)).forEach(dip ->
                words.write(String.format(Locale.ROOT, "%,.0f m", dip.metres()), scaled.across(dip.gone()), scaled.down(
                        dip.metres()) + 12, 0, 11, false, INK));
    }

    /** The heights and the distances it is read against. */
    private void ruled(final GraphicsContext g, final Scaled scaled) {
        g.setFont(Font.font("Segoe UI", 11));
        g.setFill(QUIET);
        g.setTextBaseline(VPos.CENTER);
        g.setTextAlign(TextAlignment.RIGHT);
        g.setStroke(Color.web("#e4e6e7"));
        g.setLineWidth(1);
        for (double metres = scaled.floor(); metres <= scaled.top(); metres += RUNG) {
            final double y = Math.round(scaled.down(metres)) + 0.5;
            g.strokeLine(Scaled.LEFT, y, scaled.wide() - Scaled.RIGHT, y);
            g.fillText(String.format(Locale.ROOT, "%,.0f m", metres), Scaled.LEFT - 8, y);
        }
        g.setTextAlign(TextAlignment.CENTER);
        for (double gone = 0; gone <= profile.length(); gone += Line.MARKED) {
            g.fillText(String.format("%.0f km", gone / THOUSAND), scaled.across(gone), tall - Scaled.BOTTOM / 2);
        }
    }

    private void land(final GraphicsContext g, final Scaled scaled) {
        final int count = profile.stops().size();
        final double[] x = new double[count + 2];
        final double[] y = new double[count + 2];
        for (int k = 0; k < count; k++) {
            x[k] = scaled.across(profile.stops().get(k).gone());
            y[k] = scaled.down(profile.stops().get(k).metres());
        }
        x[count] = x[count - 1];
        x[count + 1] = x[0];
        y[count] = scaled.down(scaled.floor());
        y[count + 1] = y[count];
        g.setFill(Color.web(Line.INK, 0.1));
        g.fillPolygon(x, y, count + 2);
        g.setStroke(Color.web(Line.INK));
        g.setLineWidth(2);
        g.strokePolyline(x, y, count);
    }

    private void headed(final GraphicsContext g, final Scaled scaled) {
        plan.ifPresent(one -> {
            key(g, 0, Line.INK, "the ground");
            key(g, 110, PlanDrawn.INK, one.plan().name() + ": shaded where it is over the ground, on bridges; where it "
                    + "is under, it goes round the mountainside" + (one.plan().turn() > 0 ? "; coils are spiral ramps"
                    : ""));
        });
        said(g, String.format(Locale.ROOT, "%s   ·   %.1f km   ·   from %,.0f m to %,.0f m over the sea   ·   "
                + "heights drawn %.0f times as large as distances", profile.name(), profile.length() / THOUSAND,
                profile.lowest().metres(), profile.highest().metres(), scaled.larger()));
    }

    /** What a colour stands for. */
    private void key(final GraphicsContext g, final double across, final String colour, final String said) {
        g.setStroke(Color.web(colour));
        g.setLineWidth(2.4);
        g.strokeLine(Scaled.LEFT + across, UNDER, Scaled.LEFT + across + 18, UNDER);
        g.setFont(Font.font("Microsoft YaHei", 11.5));
        g.setFill(INK);
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(said, Scaled.LEFT + across + 24, UNDER);
    }

    private void told(final GraphicsContext g, final Scaled scaled, final Profile.Stop stop) {
        final double x = scaled.across(stop.gone());
        g.setStroke(QUIET);
        g.setLineWidth(1);
        g.strokeLine(x, Scaled.TOP - 8, x, tall - Scaled.BOTTOM);
        g.setFill(Color.WHITE);
        g.fillOval(x - 6, scaled.down(stop.metres()) - 6, 12, 12);
        g.setFill(Color.web(Line.INK));
        g.fillOval(x - 4, scaled.down(stop.metres()) - 4, 8, 8);
        said(g, String.format(Locale.ROOT, "%.1f km along   ·   %,.0f m   ·   %+.0f%% slope along the line",
                stop.gone() / THOUSAND, stop.metres(), 100 * profile.steep(stop.gone(), OVER)));
        plan.ifPresent(one -> one.plan().metres(stop.gone()).ifPresent(metres -> {
            one.dot(g, x, scaled.down(metres));
            key(g, 0, PlanDrawn.INK, String.format(Locale.ROOT, "%s: %,.0f m, %.0f m %s the ground", one.plan().name(),
                    metres, Math.abs(metres - stop.metres()), metres > stop.metres() ? "over" : "under"));
        }));
    }

    private void said(final GraphicsContext g, final String said) {
        g.setFont(Font.font("Microsoft YaHei", 12.5));
        g.setFill(INK);
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(said, Scaled.LEFT, 16);
    }
}
