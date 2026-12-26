package melons.innocent.road.map;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Sweep;

import java.util.List;

/** Draws what is painted on a map's roads and between them: their lanes' lines, and the ground where two part. */
final class Marks {

    /** How near the map must be for lanes to be drawn, in points to a metre. */
    static final double LINED = 1.2;
    private static final Color INK = Color.web("#22303c");
    private static final Color JUNCTION = Color.web("#5f87b8");
    private static final double METRE = 100;
    private static final Color PAINTED = Color.web("#fbfaf6");
    private static final Color LINES = Color.web("#ffffff", 0.85);

    private final Canvas canvas;
    private final Chart chart;

    Marks(final Canvas canvas, final Chart chart) {
        this.canvas = canvas;
        this.chart = chart;
    }

    /** The ground painted between two roads that part, where it is near enough to be seen. */
    void gores(final GraphicsContext g, final Looking at) {
        if (at.scale() < LINED / 3) {
            return;
        }
        g.setFill(PAINTED);
        for (final Gore gore : chart.gores()) {
            final List<double[]> edges = gore.edges();
            g.fillPolygon(edges.stream().mapToDouble(p -> at.across(p[0], canvas.getWidth())).toArray(),
                    edges.stream().mapToDouble(p -> at.down(p[1], canvas.getHeight())).toArray(), edges.size());
        }
    }

    /** The ground of each junction; and {@code through} it every way there is, where it is near enough. */
    void junctions(final GraphicsContext g, final Looking at, final boolean through) {
        for (final Area area : chart.areas()) {
            final List<Sweep.Spot> round = area.outline().points();
            final double[] x = round.stream().mapToDouble(spot -> x(spot, at)).toArray();
            final double[] y = round.stream().mapToDouble(spot -> y(spot, at)).toArray();
            g.setFill(JUNCTION);
            g.fillPolygon(x, y, x.length);
            g.setStroke(INK);
            g.setLineWidth(at.scale() > LINED / 3 ? 1.2 : 2.5);
            g.strokePolygon(x, y, x.length);
            if (through && at.scale() > LINED) {
                g.setStroke(LINES);
                g.setLineWidth(0.8);
                area.passages().forEach(passage -> {
                    g.beginPath();
                    passage.sweep().points().forEach(spot -> g.lineTo(x(spot, at), y(spot, at)));
                    g.stroke();
                });
            }
        }
    }

    private double x(final Sweep.Spot spot, final Looking at) {
        return at.across(spot.x() / METRE, canvas.getWidth());
    }

    private double y(final Sweep.Spot spot, final Looking at) {
        return at.down(spot.z() / METRE, canvas.getHeight());
    }

    /** The lines of what of a road is {@code on} one thing: broken between its lanes, unbroken at their edges. */
    void lanes(final GraphicsContext g, final Drawn road, final Looking at, final Drawn.Carried on) {
        g.setStroke(LINES);
        g.setLineWidth(Math.max(0.7, 0.15 * at.scale()));
        final int most = road.places().stream().mapToInt(p -> p.lanes().size()).max().orElse(0);
        for (int k = 0; k < most; k++) {
            g.beginPath();
            boolean drawing = false;
            for (final Drawn.At place : road.places()) {
                final int last = place.lanes().size() - 1;
                if (k <= last && place.carried() == on) {
                    final double out = place.lanes().get(k);
                    final double x = at.across(place.x() - Math.cos(place.heading()) * out, canvas.getWidth());
                    final double y = at.down(place.z() + Math.sin(place.heading()) * out, canvas.getHeight());
                    if (drawing) {
                        g.lineTo(x, y);
                    } else {
                        g.moveTo(x, y);
                    }
                }
                drawing = k <= last && place.carried() == on;
            }
            g.setLineDashes(k == 0 || k == most - 1 ? new double[0] : new double[] {3 * at.scale(), 6 * at.scale()});
            g.stroke();
        }
        g.setLineDashes();
    }

    /** Where one road leaves another or joins it: its gate, ringed, and the nose, filled. */
    void meets(final GraphicsContext g, final Looking at) {
        final double size = Math.clamp(6 * Math.sqrt(at.scale()), 3, 9);
        g.setStroke(INK);
        g.setLineWidth(1.2);
        for (final Gore gore : chart.gores()) {
            for (final double[] place : new double[][] {gore.gate(), gore.nose()}) {
                if (place.length > 0) {
                    final double x = at.across(place[0], canvas.getWidth()) - size / 2;
                    final double y = at.down(place[1], canvas.getHeight()) - size / 2;
                    g.setFill(place == gore.nose() ? INK : Color.WHITE);
                    g.fillOval(x, y, size, size);
                    g.strokeOval(x, y, size, size);
                }
            }
        }
    }
}
