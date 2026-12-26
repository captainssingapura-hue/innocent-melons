package melons.innocent.driving.navigator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Draws the way a car is led, from where it has come to along it to its end, over the roads and under the car; and
 * where it ends. To be made and used on JavaFX's thread.
 */
final class RouteDrawn {

    /** How far apart along the route it is drawn through, in centimetres. */
    private static final double EVERY = 1_000;
    /** How wide it is drawn, in points; and how big where it ends is. */
    private static final double WIDE = 6;
    private static final double END = 8;
    private static final Color WAY = Color.web("#7b3fe4", 0.85);
    private static final Color RIM = Color.WHITE;

    private final Layout layout;
    private Optional<Route> drawn = Optional.empty();
    /** Each place it is drawn through: how far east, how far north, and how far along it. */
    private List<double[]> through = List.of();

    RouteDrawn(final Layout layout) {
        this.layout = layout;
    }

    /** {@code route} looked at so, from {@code come} along it, and where it leads. */
    void drawn(final GraphicsContext g, final Looking at, final Optional<Route> route, final double come,
               final Optional<Place> to) {
        if (!route.equals(drawn)) {
            drawn = route;
            through = route.map(this::through).orElse(List.of());
        }
        final List<double[]> ahead = through.stream().filter(place -> place[2] >= come).toList();
        if (ahead.size() > 1) {
            final double[] xs = ahead.stream().mapToDouble(place -> at.across(place[0], place[1])).toArray();
            final double[] ys = ahead.stream().mapToDouble(place -> at.down(place[0], place[1])).toArray();
            g.setLineCap(StrokeLineCap.ROUND);
            g.setLineJoin(StrokeLineJoin.ROUND);
            g.setStroke(WAY);
            g.setLineWidth(WIDE);
            g.strokePolyline(xs, ys, xs.length);
        }
        to.filter(place -> layout.lines().containsKey(place.road())).ifPresent(place -> {
            final Pose end = layout.lines().get(place.road()).at(place.along());
            final double x = at.across(end.x(), end.z());
            final double y = at.down(end.x(), end.z());
            g.setFill(RIM);
            g.fillOval(x - END - 2, y - END - 2, 2 * END + 4, 2 * END + 4);
            g.setFill(WAY);
            g.fillOval(x - END, y - END, 2 * END, 2 * END);
        });
    }

    /** The places {@code route} is drawn through. */
    private List<double[]> through(final Route route) {
        final List<double[]> places = new ArrayList<>();
        double before = 0;
        for (final Leg leg : route.legs()) {
            final double length = layout.lines().get(leg.road()).road().length();
            for (double s = leg.from(); s < leg.to() + EVERY; s += EVERY) {
                final double on = Math.min(s, leg.to());
                final Pose pose = layout.lines().get(leg.road()).at(on > length ? on - length : on);
                places.add(new double[] {pose.x(), pose.z(), before + on - leg.from()});
            }
            before += leg.length();
        }
        return places;
    }
}
