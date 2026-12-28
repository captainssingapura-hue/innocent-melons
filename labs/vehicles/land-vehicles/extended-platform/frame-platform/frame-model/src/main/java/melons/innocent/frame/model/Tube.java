package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Hole;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * What a crossmember is but for how it is fixed: its closed section, of sheet, run across from one end to the other and
 * dipping between, holes through its top and its bottom; each end cut to where it ends on the right, and its mirror. In
 * its own frame, at its middle halfway up its ends, x to the right; one closed skin, inside and out.
 *
 * @param of       its figures
 * @param thick    how thick its sheet is
 * @param end      how far out it ends, at each place ahead of its own middle
 * @param straight how much of it is level at each end
 */
public record Tube(Crossmember of, double thick, DoubleUnaryOperator end, double straight) {

    private static final int ROUND = 24;
    private static final double APART = 2;
    /** The least its corners are rounded inside. */
    private static final double SHARPEST = 0.1;
    private static final double STEP = 0.01;

    /** It cut across at one place: its outside and its inside, round. */
    private record Cut(List<Skin.Corner> outside, List<Skin.Corner> inside) {
    }

    public Mesh mesh() {
        final double reach = nearest() - 0.5;
        final List<Places.Span> spans = of.holes().stream().map(h -> new Places.Span(h.along(), h.length())).toList();
        final List<Cut> cuts = new ArrayList<>();
        cuts.add(cut(-reach, -1));
        new Places(-reach, reach, of.dip() != 0 ? APART : 2 * reach, spans).all().forEach(x -> cuts.add(cut(x, 0)));
        cuts.add(cut(reach, 1));
        final Skin skin = new Skin();
        for (int k = 1; k < cuts.size(); k++) {
            between(skin, cuts.get(k - 1), cuts.get(k));
        }
        ended(skin, cuts.getFirst(), -1);
        ended(skin, cuts.getLast(), 1);
        return skin.formed();
    }

    /** How high its middle is at {@code x}: nought by the rails. */
    public double level(final double x) {
        if (of.dip() == 0) {
            return 0;
        }
        final double down = Math.clamp((nearest() - straight - Math.abs(x)) / of.slope(), 0, 1);
        return -of.dip() * down * down * (3 - 2 * down);
    }

    /** The least far out its end is, across all its width. */
    private double nearest() {
        double least = Double.POSITIVE_INFINITY;
        for (final Ring.On on : new Ring(of.wide(), of.high(), of.round()).spots()) {
            least = Math.min(least, end.applyAsDouble(on.u()));
        }
        return least;
    }

    /** It at {@code x}; or its end on the right ({@code side} 1) or the left (-1), level with there. */
    private Cut cut(final double x, final int side) {
        final double steep = (level(x + STEP) - level(x - STEP)) / (2 * STEP);
        final double over = thick * Math.hypot(1, steep);
        return new Cut(round(new Ring(of.wide(), of.high(), of.round()), x, side, steep, 1),
                round(new Ring(of.wide() - 2 * thick, of.high() - 2 * over, Math.max(Math.min(of.round() - thick,
                        of.high() / 2 - over), SHARPEST)), x, side, steep, -1));
    }

    private List<Skin.Corner> round(final Ring ring, final double x, final int side, final double steep,
                                    final int facing) {
        final double high = level(x);
        return ring.spots().stream().map(on -> new Skin.Corner(new Vec3(side == 0 ? x
                : side * end.applyAsDouble(on.u()), high + on.v(), on.u()),
                new Vec3(-steep * on.outV(), on.outV(), on.outU()).times(facing).unit())).toList();
    }

    private void between(final Skin skin, final Cut a, final Cut b) {
        final double from = a.outside().getFirst().at().x();
        final double to = b.outside().getFirst().at().x();
        final List<List<Spot>> punched = of.holes().stream().filter(h -> h.along() > from && h.along() < to)
                .map(this::drawn).toList();
        final int n = a.outside().size();
        for (int k = 0; k < n; k++) {
            final boolean face = k >= Ring.TOP && k < Ring.TOP_END || k >= Ring.BOTTOM && k < Ring.BOTTOM_END;
            if (punched.isEmpty() || !face) {
                strip(skin, a.outside(), b.outside(), k, (k + 1) % n);
                strip(skin, a.inside(), b.inside(), k, (k + 1) % n);
            }
        }
        if (!punched.isEmpty()) {
            punched(skin, a, b, punched, Ring.TOP, Ring.TOP_END);
            punched(skin, a, b, punched, Ring.BOTTOM, Ring.BOTTOM_END);
        }
    }

    private void strip(final Skin skin, final List<Skin.Corner> a, final List<Skin.Corner> b, final int j,
                       final int k) {
        if (a.get(j).at().minus(a.get(k).at()).length() > 1e-9
                || b.get(j).at().minus(b.get(k).at()).length() > 1e-9) {
            skin.round(a.get(j), a.get(k), b.get(k), b.get(j));
        }
    }

    /**
     * Its top or its bottom between two cuts, the holes in it. The outside and the inside are each as wide as they are,
     * so drawn apart, and joined by the holes' sides.
     */
    private void punched(final Skin skin, final Cut a, final Cut b, final List<List<Spot>> holes, final int from,
                         final int to) {
        new Punch(outline(a.outside(), b.outside(), from, to), outline(a.inside(), b.inside(), from, to), holes,
                new Vec3(1, 0, 0), new Vec3(0, 0, 1), spot -> on(a.outside().get(from), b.outside().get(from), spot),
                spot -> on(a.inside().get(from), b.inside().get(from), spot)).into(skin);
    }

    private List<Spot> outline(final List<Skin.Corner> a, final List<Skin.Corner> b, final int from, final int to) {
        final List<Spot> spots = new ArrayList<>();
        a.subList(from, to + 1).forEach(c -> spots.add(new Spot(c.at().x(), c.at().z())));
        b.subList(from, to + 1).reversed().forEach(c -> spots.add(new Spot(c.at().x(), c.at().z())));
        return spots;
    }

    /** Where {@code spot}, seen from above, is on a face between two cuts. */
    private Skin.Corner on(final Skin.Corner a, final Skin.Corner b, final Spot spot) {
        final double share = (spot.u() - a.at().x()) / (b.at().x() - a.at().x());
        return new Skin.Corner(new Vec3(spot.u(), a.at().y() + (b.at().y() - a.at().y()) * share, spot.v()),
                a.facing().plus(b.facing().minus(a.facing()).times(share)));
    }

    private List<Spot> drawn(final Hole hole) {
        return new Outlines(ROUND).slot(new Spot(hole.along(), hole.up()), hole.length(), hole.high());
    }

    /** Its end, facing right (1) or left (-1). */
    private void ended(final Skin skin, final Cut at, final int side) {
        final int n = at.outside().size();
        for (int k = 0; k < n; k++) {
            final int j = (k + 1) % n;
            skin.flat(new Vec3(side, 0, 0), at.outside().get(k).at(), at.outside().get(j).at(),
                    at.inside().get(j).at(), at.inside().get(k).at());
        }
    }
}
