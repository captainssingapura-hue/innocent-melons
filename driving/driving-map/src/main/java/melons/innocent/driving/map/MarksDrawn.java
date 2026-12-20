package melons.innocent.driving.map;

import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import melons.innocent.driving.guidance.Fix;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Draws what is over the roads on the map: their names, the car, which way north is, and how long a length is. */
record MarksDrawn() {

    private static final double METRE = 100;
    /** How near the map must be for intersections to be named. */
    private static final double NAMED = 0.25;
    /** How long and wide a car is, in metres, and how small its mark may be, in points. */
    private static final double LONG = 4.8;
    private static final double WIDE = 1.9;
    private static final double LEAST = 26;
    private static final double TALL = 20;
    /** How far from the car a name is, at least, in points. */
    private static final double CLEAR = 60;

    /** The name of each road and intersection of {@code seen}, nearest to the middle, as far as they leave room. */
    void names(final GraphicsContext g, final Looking at, final List<Shape> seen, final Fix fix) {
        final double carX = at.across(fix.x(), fix.z());
        final double carY = at.down(fix.x(), fix.z());
        final Map<String, double[]> places = new LinkedHashMap<>();
        seen.stream().filter(shape -> shape.road() || at.scale() > NAMED).sorted((one, other) -> Boolean.compare(other
                .road(), one.road())).forEach(shape -> {
                    final Shape.At middle = shape.along().isEmpty() ? shape.round().getFirst() : shape.along().get(shape
                            .along().size() / 2);
                    final double x = at.across(middle.x(), middle.z());
                    final double y = at.down(middle.x(), middle.z());
                    final double off = Math.hypot(x - at.wide() / 2, y - at.tall() / 2);
                    if (x > 40 && x < at.wide() - 40 && y > TALL && y < at.tall() - TALL && Math.hypot(x - carX, y
                            - carY) > CLEAR) {
                        places.merge(shape.of(), new double[] {x, y, off, shape.road() ? 1 : 0}, (was, now) -> now[2]
                                < was[2] ? now : was);
                    }
                });
        final List<Rectangle2D> taken = new ArrayList<>();
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        places.forEach((name, place) -> {
            final double wide = 14 + 7 * name.length();
            final Rectangle2D box = new Rectangle2D(place[0] - wide / 2, place[1] - TALL / 2, wide, TALL);
            if (taken.stream().noneMatch(box::intersects)) {
                taken.add(box);
                final boolean road = place[3] > 0;
                g.setFill(road ? new Inks().ink() : Color.rgb(255, 255, 255, 0.9));
                g.fillRoundRect(box.getMinX(), box.getMinY(), wide, TALL, 8, 8);
                g.setFill(road ? Color.WHITE : new Inks().ink());
                g.fillText(name, place[0], place[1]);
            }
        });
    }

    /** The car: as big as it is, or big enough to be seen, its nose the way it heads. */
    void car(final GraphicsContext g, final Looking at, final Fix fix) {
        final double tall = LONG * at.scale();
        g.save();
        g.translate(at.across(fix.x(), fix.z()), at.down(fix.x(), fix.z()));
        g.rotate(fix.yaw() - at.up());
        g.setFill(new Inks().car());
        g.setStroke(Color.WHITE);
        g.setLineWidth(2);
        if (tall > LEAST) {
            final double wide = WIDE * at.scale();
            g.fillRoundRect(-wide / 2, -tall / 2, wide, tall, wide / 2, wide / 2);
            g.strokeRoundRect(-wide / 2, -tall / 2, wide, tall, wide / 2, wide / 2);
            g.strokePolyline(new double[] {-wide / 4, 0, wide / 4}, new double[] {-tall / 8, -tall / 3, -tall / 8}, 3);
        } else {
            final double[] x = {0, LEAST * 0.38, 0, -LEAST * 0.38};
            final double[] y = {-LEAST / 2, LEAST / 2, LEAST * 0.28, LEAST / 2};
            g.fillPolygon(x, y, x.length);
            g.strokePolygon(x, y, x.length);
        }
        g.restore();
    }

    /** Which way north is, {@code down} the window's right edge. */
    void north(final GraphicsContext g, final Looking at, final double down) {
        g.save();
        g.translate(at.wide() - 34, down);
        g.setFill(Color.rgb(255, 255, 255, 0.9));
        g.fillOval(-20, -20, 40, 40);
        g.rotate(-at.up());
        g.setFill(new Inks().car());
        g.fillPolygon(new double[] {0, 5, -5}, new double[] {-17, -4, -4}, 3);
        g.setFill(new Inks().ink());
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText("N", 0, 5);
        g.restore();
    }

    /** How long some round number of metres is, at the window's foot. */
    void scale(final GraphicsContext g, final Looking at) {
        double metres = 10_000;
        while (metres * at.scale() > 160) {
            metres = String.valueOf((long) metres).startsWith("5") ? metres / 5 : metres / 2;
        }
        final double y = at.tall() - 32;
        g.setStroke(new Inks().ink());
        g.setLineWidth(2);
        g.strokePolyline(new double[] {16, 16, 16 + metres * at.scale(), 16 + metres * at.scale()},
                new double[] {y - 5, y, y, y - 5}, 4);
        g.setFill(new Inks().ink());
        g.setFont(Font.font("Segoe UI", 12));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(metres >= 1_000 ? String.format(Locale.ROOT, "%.0f km", metres / 1_000)
                : String.format(Locale.ROOT, "%.0f m", metres), 18, y - 14);
    }
}
