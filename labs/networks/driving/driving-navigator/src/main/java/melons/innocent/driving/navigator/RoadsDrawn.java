package melons.innocent.driving.navigator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.tiles.Plate;
import melons.innocent.road.tiles.Row;

import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Draws roads as they are looked at, the higher over the lower: from near, each as wide as it is with the lines between
 * its lanes; from far, as lines.
 *
 * @param plan the roads
 */
record RoadsDrawn(Plan plan) {

    private static final double METRE = 100;
    /** How near the map must be for roads to be drawn as wide as they are, and for their lanes to be. */
    private static final double SHAPED = 0.2;
    private static final double LANED = 1.2;
    /** How long a dash between two lanes is, and from its end to the next, in metres. */
    private static final double DASH = 3;
    private static final double GAP = 6;

    /** Those of {@code road} drawn as the one the car is on, and all the rest. */
    void drawn(final GraphicsContext g, final Looking at, final String road) {
        g.setLineCap(StrokeLineCap.BUTT);
        g.setLineJoin(StrokeLineJoin.ROUND);
        final Inks inks = new Inks();
        final boolean shaped = at.scale() > SHAPED;
        plan.plates().stream().filter(plate -> plate.box().from(at.x(), at.z()) < at.reach()).forEach(plate ->
                ground(g, at, plate, inks.junction(plate.area().junction().name().equals(road))));
        seen(at).collect(Collectors.groupingBy(Length::layer, TreeMap::new, Collectors.toList())).values()
                .forEach(layer -> {
                    if (shaped) {
                        layer.forEach(length -> edges(g, at, length, inks.edge(length)));
                    }
                    layer.stream().sorted(Comparator.comparingInt(length -> length.road().equals(road) ? 2
                            : length.main() ? 1 : 0)).forEach(length -> {
                                final Color colour = inks.road(length, length.road().equals(road));
                                if (shaped) {
                                    surface(g, at, length, colour);
                                } else {
                                    far(g, at, length, colour);
                                }
                            });
                    if (at.scale() > LANED) {
                        layer.forEach(length -> lanes(g, at, length, inks.line()));
                    }
                });
    }

    /** The lengths that may be in sight, the lowest first. */
    Stream<Length> seen(final Looking at) {
        final double reach = at.reach();
        return plan.lengths().stream().filter(length -> length.box().near(at.x(), at.z(), reach));
    }

    private void edges(final GraphicsContext g, final Looking at, final Length length, final Color colour) {
        g.setStroke(colour);
        g.setLineWidth(length.lies() == Length.Lies.FLYOVER ? 3.5 : 2);
        g.beginPath();
        across(g, at, length.rows(), Row::left);
        across(g, at, length.rows(), Row::edge);
        g.stroke();
    }

    private void ground(final GraphicsContext g, final Looking at, final Plate plate, final Color colour) {
        final List<Sweep.Spot> round = plate.outline().points();
        g.setFill(colour);
        g.fillPolygon(round.stream().mapToDouble(spot -> at.across(spot.x(), spot.z())).toArray(), round.stream()
                .mapToDouble(spot -> at.down(spot.x(), spot.z())).toArray(), round.size());
    }

    private void surface(final GraphicsContext g, final Looking at, final Length length, final Color colour) {
        final List<Row> rows = length.rows();
        final int n = rows.size();
        final double[] x = new double[2 * n];
        final double[] y = new double[2 * n];
        for (int k = 0; k < n; k++) {
            final Row row = rows.get(k);
            x[k] = at.across(row.x(row.edge()), row.z(row.edge()));
            y[k] = at.down(row.x(row.edge()), row.z(row.edge()));
            x[2 * n - 1 - k] = at.across(row.x(row.left()), row.z(row.left()));
            y[2 * n - 1 - k] = at.down(row.x(row.left()), row.z(row.left()));
        }
        g.setFill(colour);
        g.fillPolygon(x, y, 2 * n);
        // the hair between it and the next length covered over
        final Row last = rows.getLast();
        g.setStroke(colour);
        g.setLineWidth(1);
        g.strokeLine(at.across(last.x(last.left()), last.z(last.left())), at.down(last.x(last.left()), last.z(last
                .left())), x[n - 1], y[n - 1]);
    }

    private void far(final GraphicsContext g, final Looking at, final Length length, final Color colour) {
        g.setStroke(colour);
        g.setLineWidth(length.main() ? 3 : 1.6);
        g.beginPath();
        final List<Row> rows = length.rows();
        final int step = Math.max(1, (int) (0.05 / at.scale()));
        for (int k = 0; k < rows.size(); k = k == rows.size() - 1 ? rows.size() : Math.min(rows.size() - 1, k + step)) {
            final Row row = rows.get(k);
            final double middle = (row.left() + row.edge()) / 2;
            to(g, at, row, middle, k == 0);
        }
        g.stroke();
    }

    /** The lines between lanes, dashed; those at the lanes' edges left to the road's own. */
    private void lanes(final GraphicsContext g, final Looking at, final Length length, final Color colour) {
        g.setStroke(colour);
        g.setLineWidth(Math.max(1, 0.15 * at.scale()));
        g.setLineDashes(DASH * at.scale(), GAP * at.scale());
        final List<Row> rows = length.rows();
        final int most = rows.stream().mapToInt(row -> row.lines().size()).max().orElse(0);
        for (int line = 1; line < most - 1; line++) {
            g.setLineDashOffset(rows.getFirst().s() / METRE * at.scale());
            g.beginPath();
            boolean going = false;
            for (final Row row : rows) {
                final boolean has = line < row.lines().size() - 1;
                if (has) {
                    to(g, at, row, row.lines().get(line), !going);
                }
                going = has;
            }
            g.stroke();
        }
        g.setLineDashes();
    }

    private void across(final GraphicsContext g, final Looking at, final List<Row> rows,
                        final ToDoubleFunction<Row> side) {
        for (int k = 0; k < rows.size(); k++) {
            to(g, at, rows.get(k), side.applyAsDouble(rows.get(k)), k == 0);
        }
    }

    private void to(final GraphicsContext g, final Looking at, final Row row, final double across,
                    final boolean first) {
        final double x = at.across(row.x(across), row.z(across));
        final double y = at.down(row.x(across), row.z(across));
        if (first) {
            g.moveTo(x, y);
        } else {
            g.lineTo(x, y);
        }
    }
}
