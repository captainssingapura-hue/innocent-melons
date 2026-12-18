package melons.innocent.road.map;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import java.util.List;

/**
 * Letters a map: the roads' names, the places', and how far a kilometre is.
 *
 * @param canvas what is drawn on
 * @param chart  what is drawn
 */
record Lettering(Canvas canvas, Chart chart) {

    private static final Color INK = Color.web("#22303c");
    private static final Color PAPER = Color.web("#f4f2ec", 0.82);
    private static final String LETTERS = "Segoe UI";
    /** Places may be named in Chinese, which is to be in one hand, and is as wide as it is high. */
    private static final String PLACES = "Microsoft YaHei";
    private static final double WIDEST = 13;
    /** How many points over a place its name is. */
    private static final double OVER = 20;
    /** How wide a name's sign is for each letter, and at least. */
    private static final double LETTER = 8.5;
    private static final double SIGN = 42;

    /** All of it, {@code seen} being the roads in sight. */
    void lettered(final GraphicsContext g, final List<Drawn> seen, final Looking at) {
        names(g, seen, at);
        places(g, at);
        scale(g, at);
    }

    /** The places named, each on paper of its own a little over where it is. */
    private void places(final GraphicsContext g, final Looking at) {
        g.setFont(Font.font(PLACES, FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        for (final Named place : chart.of().places()) {
            final double x = at.across(place.x(), canvas.getWidth());
            final double y = at.down(place.z(), canvas.getHeight()) - OVER;
            final double wide = WIDEST * place.name().length() + 8;
            g.setFill(PAPER);
            g.fillRoundRect(x - wide / 2, y - 9, wide, 18, 6, 6);
            g.setFill(INK);
            g.fillText(place.name(), x, y);
        }
    }

    /** Each expressway's name, at the middle of its longest carriageway in sight. */
    private void names(final GraphicsContext g, final List<Drawn> seen, final Looking at) {
        g.setFont(Font.font(LETTERS, FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        for (final Drawn road : seen) {
            final String name = road.mapped().road().name();
            if (road.main() && name.endsWith(" 1") && name.length() < 12) {
                final List<Drawn.At> within = road.places().stream().filter(p -> Math.abs(at.across(p.x(),
                        canvas.getWidth()) - canvas.getWidth() / 2) < canvas.getWidth() / 2 - 40
                        && Math.abs(at.down(p.z(), canvas.getHeight()) - canvas.getHeight() / 2)
                        < canvas.getHeight() / 2 - 30).toList();
                if (!within.isEmpty()) {
                    final Drawn.At middle = within.get(within.size() / 2);
                    final double x = at.across(middle.middleX(), canvas.getWidth());
                    final double y = at.down(middle.middleZ(), canvas.getHeight());
                    g.setFill(INK);
                    final double wide = Math.max(SIGN, LETTER * (name.length() - 2) + 14);
                    g.fillRoundRect(x - wide / 2, y - 11, wide, 22, 8, 8);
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
        g.setFont(Font.font(LETTERS, 12));
        g.fillText(metres >= 1_000 ? String.format("%.0f km", metres / 1_000) : String.format("%.0f m", metres), 20,
                y - 11);
    }
}
