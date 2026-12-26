package melons.innocent.road.map;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import melons.innocent.road.tracing.Trace;

import java.util.List;

/** Draws a map's roads as they are looked at: our roads over the real ones' lines. */
final class MapView {

    private static final Color PAPER = Color.web("#f4f2ec");
    private static final Color INK = Color.web("#22303c");
    private static final Color REAL = Color.web("#1d1d1f");
    private static final Color CASING = Color.web("#5b6670");
    private static final Color PLAIN = Color.web("#e0912f");
    private static final Color SLIP = Color.web("#edc98f");
    private static final Color STREET = Color.web("#b9c3cc");
    private static final Color WRONG = Color.web("#b3189b");
    /** How near to the real line, in metres, and the colour of it. */
    static final double[] NEAR = {1, 2, 4};
    static final List<Color> COLOURS = List.of(Color.web("#2f9e62"), Color.web("#a9c03a"), Color.web("#eda12b"),
            Color.web("#d63a2f"));
    private static final Color UNDER = Color.web("#d3cec1");
    private static final double METRE = 100;
    /** How near the map must be for roads to be drawn as they lie, and not as lines. */
    private static final double SHAPED = 0.25;

    private final Canvas canvas;
    private final Chart chart;
    private final Marks marks;

    MapView(final Canvas canvas, final Chart chart) {
        this.canvas = canvas;
        this.chart = chart;
        this.marks = new Marks(canvas, chart);
    }

    /** Draws it, looked at so, so much of it shown. */
    void draw(final Looking at, final Shown shown) {
        final GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(PAPER);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setLineCap(StrokeLineCap.BUTT);
        g.setLineJoin(StrokeLineJoin.ROUND);
        under(g, at);
        final List<Drawn> seen = chart.roads().stream().filter(road -> shown.shows(road) && inSight(road, at)).toList();
        for (final Drawn.Carried carried : new Drawn.Carried[] {Drawn.Carried.TUNNEL, Drawn.Carried.GROUND,
            Drawn.Carried.BRIDGE}) {
            for (final boolean casing : new boolean[] {true, false}) {
                seen.forEach(road -> {
                    road(g, road, at, shown, carried, casing);
                    if (!casing && at.scale() > Marks.LINED) {
                        marks.lanes(g, road, at, carried);
                    }
                });
            }
        }
        marks.gores(g, at);
        marks.junctions(g, at, shown.meets());
        if (shown.real()) {
            seen.forEach(road -> real(g, road, at));
        }
        if (shown.wrong()) {
            seen.forEach(road -> wrong(g, road, at));
        }
        if (shown.meets() && at.scale() > 0.05) {
            marks.meets(g, at);
        }
        new Lettering(canvas, chart).lettered(g, seen, at);
    }

    /** Other roads there, as the map they come from has them. */
    private void under(final GraphicsContext g, final Looking at) {
        g.setStroke(UNDER);
        g.setLineWidth(Math.clamp(6 * at.scale(), 1, 7));
        for (final Trace trace : chart.of().under()) {
            g.beginPath();
            trace.places().forEach(place -> g.lineTo(at.across(place.x() / METRE, canvas.getWidth()),
                    at.down(place.z() / METRE, canvas.getHeight())));
            g.stroke();
        }
    }

    private boolean inSight(final Drawn road, final Looking at) {
        final double wide = canvas.getWidth() / at.scale() / 2 + 50;
        final double tall = canvas.getHeight() / at.scale() / 2 + 50;
        final double[] m = road.middle();
        return m[0] < at.x() + wide && m[1] > at.x() - wide && m[2] < at.z() + tall && m[3] > at.z() - tall;
    }

    /** What of a road is {@code on} one thing, as wide as it is or wide enough to be seen: its casing, or it. */
    private void road(final GraphicsContext g, final Drawn road, final Looking at, final Shown shown,
                      final Drawn.Carried on, final boolean casing) {
        final List<Drawn.At> places = road.places();
        final int step = Math.max(1, (int) (1 / at.scale() / 10));
        int from = 0;
        while (from < places.size() - 1) {
            int to = from;
            final Color colour = colour(road, places.get(from), shown);
            final Drawn.Carried carried = places.get(from).carried();
            while (to < places.size() - 1 && (to == from || places.get(to).carried() == carried
                    && colour(road, places.get(to), shown).equals(colour))) {
                to = Math.min(places.size() - 1, to + step);
            }
            final double wide = Math.max(road.main() ? 2.2 : 1.3, places.get(from).wide() * at.scale());
            g.setGlobalAlpha(carried == Drawn.Carried.TUNNEL ? 0.45 : 1);
            if (casing) {
                g.setStroke(carried == Drawn.Carried.BRIDGE ? INK : CASING);
                g.setLineWidth(wide + (carried == Drawn.Carried.BRIDGE ? 2.4 : 1.2));
            } else {
                g.setStroke(colour);
                g.setLineWidth(wide);
            }
            if (carried == on && at.scale() > SHAPED) {
                shape(g, places.subList(from, to + 1), at, casing, colour);
            } else if (carried == on && (!casing || at.scale() > 0.03)) {
                line(g, places, from, to, step, at);
            }
            from = to;
        }
        g.setGlobalAlpha(1);
    }

    /** A stretch of road as it lies, from its right edge to its left; or its outline. */
    private void shape(final GraphicsContext g, final List<Drawn.At> places, final Looking at, final boolean outline,
                       final Color colour) {
        final int n = places.size();
        final double[] x = new double[2 * n];
        final double[] y = new double[2 * n];
        for (int k = 0; k < n; k++) {
            final Drawn.At place = places.get(k);
            x[k] = at.across(place.x(), canvas.getWidth());
            y[k] = at.down(place.z(), canvas.getHeight());
            x[2 * n - 1 - k] = at.across(place.x() - Math.cos(place.heading()) * place.wide(), canvas.getWidth());
            y[2 * n - 1 - k] = at.down(place.z() + Math.sin(place.heading()) * place.wide(), canvas.getHeight());
        }
        if (outline) {
            g.setLineWidth(places.getFirst().carried() == Drawn.Carried.BRIDGE ? 2.6 : 1.2);
            g.strokePolygon(x, y, 2 * n);
        } else {
            g.setFill(colour);
            g.fillPolygon(x, y, 2 * n);
        }
    }

    private void line(final GraphicsContext g, final List<Drawn.At> places, final int from, final int to,
                      final int step, final Looking at) {
        g.beginPath();
        for (int k = from; k <= to; k = k == to ? to + 1 : Math.min(to, k + step)) {
            final double x = at.across(places.get(k).middleX(), canvas.getWidth());
            final double y = at.down(places.get(k).middleZ(), canvas.getHeight());
            if (k == from) {
                g.moveTo(x, y);
            } else {
                g.lineTo(x, y);
            }
        }
        g.stroke();
    }

    private Color colour(final Drawn road, final Drawn.At at, final Shown shown) {
        if (!shown.near()) {
            return road.main() ? PLAIN : road.street() ? STREET : SLIP;
        }
        int k = 0;
        while (k < NEAR.length && at.off() > NEAR[k]) {
            k++;
        }
        return COLOURS.get(k);
    }

    /** The real road's line, moved as ours is to its right edge: every place it was mapped at. */
    private void real(final GraphicsContext g, final Drawn road, final Looking at) {
        if (at.scale() < 0.15) {
            return;
        }
        g.setStroke(REAL);
        g.setFill(REAL);
        g.setLineWidth(1);
        g.beginPath();
        for (final Trace.Place place : road.mapped().real().places()) {
            g.lineTo(at.across(place.x() / METRE, canvas.getWidth()), at.down(place.z() / METRE,
                    canvas.getHeight()));
        }
        g.stroke();
        if (at.scale() > 0.6) {
            for (final Trace.Place place : road.mapped().real().places()) {
                g.fillOval(at.across(place.x() / METRE, canvas.getWidth()) - 2.5, at.down(place.z() / METRE,
                        canvas.getHeight()) - 2.5, 5, 5);
            }
        }
    }

    private void wrong(final GraphicsContext g, final Drawn road, final Looking at) {
        g.setStroke(WRONG);
        g.setLineWidth(Math.max(2.5, 2 * at.scale()));
        chart.wrong().getOrDefault(road.mapped().road().name(), List.of()).forEach(finding -> {
            final double apart = road.places().getLast().s() / (road.places().size() - 1);
            final int last = road.places().size() - 1;
            line(g, road.places(), Math.clamp((int) (finding.from() / METRE / apart), 0, last),
                    Math.clamp((int) Math.ceil(finding.to() / METRE / apart), 0, last), 1, at);
        });
    }

}
