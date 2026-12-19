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
    /** Under what slope it is as good as level. */
    private static final double LEVEL = 0.005;
    /** How far a coil goes to either side, in how many steps it goes round, and how far off it is written of. */
    private static final double COIL = 8;
    private static final int ROUND = 16;
    private static final double BESIDE = 44;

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
        for (int k = 1; k < levels.size(); k++) {
            final double across = at.across(levels.get(k - 1).gone());
            final double from = at.down(levels.get(k - 1).metres());
            final double to = at.down(levels.get(k).metres());
            if (plan.turns(k) > 0) {
                coiled(g, across, from, to, plan.turns(k));
            } else {
                g.strokeLine(across, from, at.across(levels.get(k).gone()), to);
            }
        }
        for (final Plan.Level one : levels) {
            dot(g, at.across(one.gone()), at.down(one.metres()));
        }
    }

    /** A ramp winding up or down at one place, seen from beside it: as many times to and fro as it has turns. */
    private void coiled(final GraphicsContext g, final double across, final double from, final double to,
                        final int turns) {
        final int steps = turns * ROUND;
        final double[] x = new double[steps + 1];
        final double[] y = new double[steps + 1];
        for (int k = 0; k <= steps; k++) {
            x[k] = across + COIL * Math.sin(2 * Math.PI * k / ROUND);
            y[k] = from + (to - from) * k / steps;
        }
        g.strokePolyline(x, y, steps + 1);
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
            if (plan.turns(k) > 0) {
                wound(words, at, k);
                continue;
            }
            final double middle = (levels.get(k - 1).gone() + levels.get(k).gone()) / 2;
            final double metres = plan.metres(middle).orElseThrow();
            final String slope = Math.abs(plan.slope(k)) < LEVEL ? "level" : String.format(Locale.ROOT, "%+.0f%%", 100
                    * plan.slope(k));
            words.write(slope, at.across(middle), at.down(metres) + side(middle, metres), 0, 12, true, WORDS);
        }
        for (final Plan.Level one : levels) {
            words.write(String.format(Locale.ROOT, "%,.0f", one.metres()), at.across(one.gone()), at.down(one.metres())
                    + side(one.gone(), one.metres()), 0, 11, false, WORDS);
        }
    }

    private void wound(final Lettering words, final Scaled at, final int k) {
        final Plan.Level from = plan.levels().get(k - 1);
        final Plan.Level to = plan.levels().get(k);
        final double down = at.down((from.metres() + to.metres()) / 2);
        final double across = at.across(to.gone()) + BESIDE;
        words.write(plan.turns(k) + " turns", across, down - OFF, 0, 12, true, WORDS);
        words.write(String.format(Locale.ROOT, "%+.0f m", to.metres() - from.metres()), across, down + OFF, 0, 12,
                true, WORDS);
    }

    private double side(final double gone, final double metres) {
        return metres > profile.at(gone).metres() ? -OFF : OFF;
    }
}
