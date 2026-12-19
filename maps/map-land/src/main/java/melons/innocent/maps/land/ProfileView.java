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
 * much as is written over it. What is pointed at along it is told of, there and to whoever else asks.
 */
final class ProfileView extends Pane {

    private static final double TALL = 210;
    private static final double LEFT = 62;
    private static final double RIGHT = 22;
    private static final double TOP = 52;
    private static final double BOTTOM = 26;
    private static final double RUNG = 200;
    /** How far from the heights it is read against the middle of a name is at least. */
    private static final double ROOM = 18;
    private static final double THOUSAND = 1_000;
    /** How deep a dip is to be for its height to be written, and over how many metres a slope is told. */
    private static final double DEEP = 150;
    private static final double OVER = 200;
    private static final Color INK = Color.web("#22303c");
    private static final Color QUIET = Color.web("#5d6973");

    private final Profile profile;
    private final Consumer<Optional<Profile.Stop>> pointed;
    private final Canvas canvas = new Canvas();
    private final double floor;
    private final double top;
    private Optional<Profile.Stop> at = Optional.empty();

    ProfileView(final Profile profile, final Consumer<Optional<Profile.Stop>> pointed) {
        this.profile = profile;
        this.pointed = pointed;
        this.floor = RUNG * Math.floor(profile.lowest().metres() / RUNG);
        this.top = RUNG * Math.ceil(profile.highest().metres() / RUNG);
        getChildren().add(canvas);
        setMinHeight(TALL);
        setPrefHeight(TALL);
        setMaxHeight(TALL);
        setStyle("-fx-background-color: white; -fx-border-color: #d5d8da transparent transparent transparent;");
        canvas.widthProperty().bind(widthProperty());
        canvas.setHeight(TALL);
        canvas.widthProperty().addListener((seen, was, now) -> draw());
        canvas.setOnMouseMoved(over -> point(Optional.of(profile.at((over.getX() - LEFT) / (canvas.getWidth() - LEFT
                - RIGHT) * profile.length()))));
        canvas.setOnMouseExited(left -> point(Optional.empty()));
    }

    private void point(final Optional<Profile.Stop> stop) {
        at = stop;
        draw();
        pointed.accept(stop);
    }

    private double across(final Profile.Stop stop) {
        return LEFT + stop.gone() / profile.length() * (canvas.getWidth() - LEFT - RIGHT);
    }

    private double down(final double metres) {
        return TALL - BOTTOM - (metres - floor) / (top - floor) * (TALL - TOP - BOTTOM);
    }

    private void draw() {
        final double wide = canvas.getWidth();
        if (wide <= LEFT + RIGHT) {
            return;
        }
        final GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, wide, TALL);
        ruled(g, wide);
        land(g);
        final Lettering words = new Lettering(g, wide, TALL);
        at.ifPresentOrElse(stop -> told(g, stop), () -> headed(g, wide));
        profile.passed().stream().sorted(Comparator.comparingDouble(one -> -one.stop().metres())).forEach(one ->
                words.write(one.name(), Math.max(across(one.stop()), LEFT + ROOM), down(one.stop().metres()) - 12, 0,
                        12, true, INK));
        profile.dips(DEEP).stream().sorted(Comparator.comparingDouble(Profile.Stop::metres)).forEach(dip ->
                words.write(String.format(Locale.ROOT, "%,.0f m", dip.metres()), across(dip), down(dip.metres())
                        + 12, 0, 11, false, INK));
    }

    /** The heights and the distances it is read against. */
    private void ruled(final GraphicsContext g, final double wide) {
        g.setFont(Font.font("Segoe UI", 11));
        g.setFill(QUIET);
        g.setTextBaseline(VPos.CENTER);
        g.setTextAlign(TextAlignment.RIGHT);
        g.setStroke(Color.web("#e4e6e7"));
        g.setLineWidth(1);
        for (double metres = floor; metres <= top; metres += RUNG) {
            final double y = Math.round(down(metres)) + 0.5;
            g.strokeLine(LEFT, y, wide - RIGHT, y);
            g.fillText(String.format(Locale.ROOT, "%,.0f m", metres), LEFT - 8, y);
        }
        g.setTextAlign(TextAlignment.CENTER);
        for (double gone = 0; gone <= profile.length(); gone += Line.MARKED) {
            g.fillText(String.format("%.0f km", gone / THOUSAND), across(profile.at(gone)), TALL - BOTTOM / 2);
        }
    }

    private void land(final GraphicsContext g) {
        final int count = profile.stops().size();
        final double[] x = new double[count + 2];
        final double[] y = new double[count + 2];
        for (int k = 0; k < count; k++) {
            x[k] = across(profile.stops().get(k));
            y[k] = down(profile.stops().get(k).metres());
        }
        x[count] = x[count - 1];
        x[count + 1] = x[0];
        y[count] = down(floor);
        y[count + 1] = y[count];
        g.setFill(Color.web(Line.INK, 0.1));
        g.fillPolygon(x, y, count + 2);
        g.setStroke(Color.web(Line.INK));
        g.setLineWidth(2);
        g.strokePolyline(x, y, count);
    }

    private void headed(final GraphicsContext g, final double wide) {
        final double larger = (TALL - TOP - BOTTOM) / (top - floor) / ((wide - LEFT - RIGHT) / profile.length());
        said(g, String.format(Locale.ROOT, "%s   ·   %.1f km   ·   from %,.0f m to %,.0f m over the sea   ·   "
                + "heights drawn %.0f times as large as distances", profile.name(), profile.length() / THOUSAND,
                profile.lowest().metres(), profile.highest().metres(), larger));
    }

    private void told(final GraphicsContext g, final Profile.Stop stop) {
        final double x = across(stop);
        g.setStroke(QUIET);
        g.setLineWidth(1);
        g.strokeLine(x, TOP - 8, x, TALL - BOTTOM);
        g.setFill(Color.WHITE);
        g.fillOval(x - 6, down(stop.metres()) - 6, 12, 12);
        g.setFill(Color.web(Line.INK));
        g.fillOval(x - 4, down(stop.metres()) - 4, 8, 8);
        said(g, String.format(Locale.ROOT, "%.1f km along   ·   %,.0f m   ·   %+.0f%% slope along the line",
                stop.gone() / THOUSAND, stop.metres(), 100 * profile.steep(stop.gone(), OVER)));
    }

    private void said(final GraphicsContext g, final String said) {
        g.setFont(Font.font("Microsoft YaHei", 12.5));
        g.setFill(INK);
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(said, LEFT, 16);
    }
}
