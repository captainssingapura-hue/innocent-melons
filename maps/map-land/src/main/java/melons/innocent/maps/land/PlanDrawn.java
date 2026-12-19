package melons.innocent.maps.land;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Locale;

/**
 * A plan drawn over the profile it is made on: its slopes and the heights between them written along it, and filled in
 * wherever it is higher than the land, on something built.
 *
 * @param plan    the plan
 * @param profile how the land goes along the same course
 */
record PlanDrawn(Plan plan, Profile profile) {

    static final String INK = "#d1480f";
    private static final Color WORDS = Color.web("#22303c");
    private static final double DOT = 3.5;
    private static final double OFF = 13;

    void lined(final GraphicsContext g, final Scaled at) {
        g.setStroke(Color.web(INK, 0.35));
        g.setLineWidth(1.5);
        for (double across = Scaled.LEFT; across < at.wide() - Scaled.RIGHT; across++) {
            final double x = across;
            final double land = profile.at(at.gone(x)).metres();
            plan.metres(at.gone(x)).ifPresent(metres -> {
                if (metres > land) {
                    g.strokeLine(x, at.down(metres), x, at.down(land));
                }
            });
        }
        final List<Plan.Level> levels = plan.levels();
        g.setStroke(Color.web(INK));
        g.setLineWidth(2.4);
        g.strokePolyline(levels.stream().mapToDouble(one -> at.across(one.gone())).toArray(), levels.stream()
                .mapToDouble(one -> at.down(one.metres())).toArray(), levels.size());
        for (final Plan.Level one : levels) {
            dot(g, at.across(one.gone()), at.down(one.metres()));
        }
    }

    void dot(final GraphicsContext g, final double across, final double down) {
        g.setFill(Color.WHITE);
        g.fillOval(across - DOT - 2, down - DOT - 2, 2 * DOT + 4, 2 * DOT + 4);
        g.setFill(Color.web(INK));
        g.fillOval(across - DOT, down - DOT, 2 * DOT, 2 * DOT);
    }

    /** Its slopes, over it or under it, whichever is clear of the land's own line; then its heights. */
    void written(final Lettering words, final Scaled at) {
        final List<Plan.Level> levels = plan.levels();
        for (int k = 1; k < levels.size(); k++) {
            final double middle = (levels.get(k - 1).gone() + levels.get(k).gone()) / 2;
            final double metres = plan.metres(middle).orElseThrow();
            words.write(String.format(Locale.ROOT, "%+.0f%%", 100 * plan.slope(k)), at.across(middle), at.down(metres)
                    + side(middle, metres), 0, 12, true, WORDS);
        }
        for (final Plan.Level one : levels) {
            words.write(String.format(Locale.ROOT, "%,.0f", one.metres()), at.across(one.gone()), at.down(one.metres())
                    + side(one.gone(), one.metres()), 0, 11, false, WORDS);
        }
    }

    private double side(final double gone, final double metres) {
        return metres > profile.at(gone).metres() ? -OFF : OFF;
    }
}
