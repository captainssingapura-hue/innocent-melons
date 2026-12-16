package melons.innocent.singapore.map;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import melons.innocent.road.tracing.Trace;

import java.util.List;

/** Draws the island's expressways as they are looked at: our roads over the real ones' lines. */
final class MapView {

    private static final Color PAPER = Color.web("#f4f2ec");
    private static final Color INK = Color.web("#22303c");
    private static final Color REAL = Color.web("#1d1d1f");
    private static final Color CASING = Color.web("#5b6670");
    private static final Color PLAIN = Color.web("#e0912f");
    private static final Color SLIP = Color.web("#edc98f");
    private static final Color WRONG = Color.web("#b3189b");
    /** How near to the real line, in metres, and the colour of it. */
    static final double[] NEAR = {1, 2, 4};
    static final List<Color> COLOURS = List.of(Color.web("#2f9e62"), Color.web("#a9c03a"), Color.web("#eda12b"),
            Color.web("#d63a2f"));
    private static final double METRE = 100;
    /** How near the map must be for roads to be drawn as they lie, and not as lines. */
    private static final double SHAPED = 0.25;

    private final Canvas canvas;
    private final Island island;
    private final Marks marks;

    MapView(final Canvas canvas, final Island island) {
        this.canvas = canvas;
        this.island = island;
        this.marks = new Marks(canvas, island);
    }

    /** Draws it, looked at so, so much of it shown. */
    void draw(final Looking at, final Shown shown) {
        final GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(PAPER);
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setLineCap(StrokeLineCap.BUTT);
        g.setLineJoin(StrokeLineJoin.ROUND);
        final List<Drawn> seen = island.roads().stream().filter(road -> (shown.slips() || road.main())
                && inSight(road, at)).toList();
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
        if (shown.real()) {
            seen.forEach(road -> real(g, road, at));
        }
        if (shown.wrong()) {
            seen.forEach(road -> wrong(g, road, at));
        }
        if (shown.meets() && at.scale() > 0.05) {
            marks.meets(g, at);
        }
        names(g, seen, at);
        scale(g, at);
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
            return road.main() ? PLAIN : SLIP;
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
        island.wrong().getOrDefault(road.mapped().road().name(), List.of()).forEach(finding -> {
            final double apart = road.places().getLast().s() / (road.places().size() - 1);
            final int last = road.places().size() - 1;
            line(g, road.places(), Math.clamp((int) (finding.from() / METRE / apart), 0, last),
                    Math.clamp((int) Math.ceil(finding.to() / METRE / apart), 0, last), 1, at);
        });
    }

    /** Each expressway's name, at the middle of its longest carriageway in sight. */
    private void names(final GraphicsContext g, final List<Drawn> seen, final Looking at) {
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        for (final Drawn road : seen) {
            final String name = road.mapped().road().name();
            if (road.main() && name.endsWith(" 1") && name.length() < 7) {
                final List<Drawn.At> within = road.places().stream().filter(p -> Math.abs(at.across(p.x(),
                        canvas.getWidth()) - canvas.getWidth() / 2) < canvas.getWidth() / 2 - 40
                        && Math.abs(at.down(p.z(), canvas.getHeight()) - canvas.getHeight() / 2)
                        < canvas.getHeight() / 2 - 30).toList();
                if (!within.isEmpty()) {
                    final Drawn.At middle = within.get(within.size() / 2);
                    final double x = at.across(middle.middleX(), canvas.getWidth());
                    final double y = at.down(middle.middleZ(), canvas.getHeight());
                    g.setFill(INK);
                    g.fillRoundRect(x - 21, y - 11, 42, 22, 8, 8);
                    g.setFill(Color.WHITE);
                    g.fillText(name.substring(0, name.length() - 2), x, y);
                }
            }
        }
    }

    private void scale(final GraphicsContext g, final Looking at) {
        double metres = 10_000;
        while (metres * at.scale() > 220) {
            metres /= 10;
        }
        if (metres * 5 * at.scale() < 220) {
            metres *= 5;
        }
        final double y = canvas.getHeight() - 22;
        g.setStroke(INK);
        g.setLineWidth(2);
        g.strokeLine(20, y, 20 + metres * at.scale(), y);
        g.setFill(INK);
        g.setTextAlign(TextAlignment.LEFT);
        g.setFont(Font.font("Segoe UI", 12));
        g.fillText(metres >= 1_000 ? String.format("%.0f km", metres / 1_000) : String.format("%.0f m", metres), 20,
                y - 11);
    }
}
