package melons.innocent.driving.map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import melons.innocent.driving.guidance.Along;
import melons.innocent.road.sections.Routes;

import java.util.List;
import java.util.Optional;

/**
 * Draws the way one is led, from how far one has come along it to its end, over the roads; and where it ends. To be
 * used on JavaFX's thread.
 */
final class WayDrawn {

    private static final double WIDE = 6;
    private static final double END = 8;

    private final Along along;
    private Optional<Routes.Route> drawn = Optional.empty();
    private List<Along.Place> through = List.of();

    WayDrawn(final Along along) {
        this.along = along;
    }

    void drawn(final GraphicsContext g, final Looking at, final Optional<Routes.Route> route, final double come) {
        if (!route.equals(drawn)) {
            drawn = route;
            through = route.map(along::places).orElse(List.of());
        }
        final List<Along.Place> ahead = through.stream().filter(place -> place.gone() >= come).toList();
        if (ahead.isEmpty()) {
            return;
        }
        final Color way = new Inks().way();
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        g.setStroke(way);
        g.setLineWidth(WIDE);
        g.strokePolyline(ahead.stream().mapToDouble(place -> at.across(place.x(), place.z())).toArray(), ahead.stream()
                .mapToDouble(place -> at.down(place.x(), place.z())).toArray(), ahead.size());
        final double x = at.across(ahead.getLast().x(), ahead.getLast().z());
        final double y = at.down(ahead.getLast().x(), ahead.getLast().z());
        g.setFill(Color.WHITE);
        g.fillOval(x - END - 2, y - END - 2, 2 * END + 4, 2 * END + 4);
        g.setFill(way);
        g.fillOval(x - END, y - END, 2 * END, 2 * END);
    }
}
