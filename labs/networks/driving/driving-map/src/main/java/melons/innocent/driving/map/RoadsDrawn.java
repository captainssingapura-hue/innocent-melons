package melons.innocent.driving.map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Draws roads as they are looked at, the higher over the lower: from near, each as wide as it is with the lines between
 * its lanes; from afar, as lines.
 */
record RoadsDrawn(Shapes shapes) {

    /** How near the map must be for roads to be drawn as wide as they are, and for their lanes to be. */
    private static final double SHAPED = 0.2;
    private static final double LANED = 1.2;
    /** How long a dash between two lanes is, and from its end to the next, in metres. */
    private static final double DASH = 3;
    private static final double GAP = 6;
    /** What is within so much of a height is drawn together, so that no edge lies over what goes on from it. */
    private static final double STOREY = 350;

    /** All in sight, {@code section} as the one that one is on. */
    void drawn(final GraphicsContext g, final Looking at, final String section) {
        g.setLineCap(StrokeLineCap.BUTT);
        g.setLineJoin(StrokeLineJoin.ROUND);
        final Inks inks = new Inks();
        seen(at).collect(Collectors.groupingBy(shape -> (long) Math.floor(shape.up() / STOREY), TreeMap::new, Collectors
                .toList())).values().forEach(layer -> {
                    if (at.scale() > SHAPED) {
                        layer.forEach(shape -> lines(g, at, shape.edges(), inks.edge(), 3));
                    }
                    layer.stream().filter(shape -> !shape.section().equals(section)).forEach(shape -> surface(g, at,
                            shape, inks.surface(shape.road(), false)));
                    layer.stream().filter(shape -> shape.section().equals(section)).forEach(shape -> surface(g, at,
                            shape, inks.surface(shape.road(), true)));
                    if (at.scale() > LANED) {
                        layer.forEach(shape -> marked(g, at, shape, inks));
                    }
                });
    }

    /** Those that may be in sight, the lowest first. */
    Stream<Shape> seen(final Looking at) {
        final double reach = at.reach();
        return shapes.all().stream().filter(shape -> shape.box().near(at.x(), at.z(), reach));
    }

    private void surface(final GraphicsContext g, final Looking at, final Shape shape, final Color colour) {
        final Inks inks = new Inks();
        if (at.scale() <= SHAPED) {
            // from so far an intersection is the road's way on, and is drawn as dark
            lines(g, at, List.of(shape.along()), colour.equals(inks.surface(false, false)) ? inks.surface(true, false)
                    : colour, shape.road() ? 3 : 2);
            return;
        }
        final double[] x = shape.round().stream().mapToDouble(to -> at.across(to.x(), to.z())).toArray();
        final double[] y = shape.round().stream().mapToDouble(to -> at.down(to.x(), to.z())).toArray();
        g.setFill(colour);
        g.fillPolygon(x, y, x.length);
        // the hair between it and the next covered over
        g.setStroke(colour);
        g.setLineWidth(0.8);
        g.strokePolygon(x, y, x.length);
    }

    private void marked(final GraphicsContext g, final Looking at, final Shape shape, final Inks inks) {
        final double wide = Math.max(1, 0.15 * at.scale());
        lines(g, at, shape.middles(), inks.middle(), 2 * wide);
        g.setLineDashes(DASH * at.scale(), GAP * at.scale());
        lines(g, at, shape.lanes(), inks.line(), wide);
        g.setLineDashes();
    }

    private void lines(final GraphicsContext g, final Looking at, final List<List<Shape.At>> lines, final Color colour,
                       final double wide) {
        g.setStroke(colour);
        g.setLineWidth(wide);
        for (final List<Shape.At> line : lines) {
            g.strokePolyline(line.stream().mapToDouble(to -> at.across(to.x(), to.z())).toArray(), line.stream()
                    .mapToDouble(to -> at.down(to.x(), to.z())).toArray(), line.size());
        }
    }
}
