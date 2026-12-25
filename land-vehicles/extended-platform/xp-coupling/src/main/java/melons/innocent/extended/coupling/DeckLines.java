package melons.innocent.extended.coupling;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A fifth wheel's outlines, seen from above, out to the right and ahead of the middle of the trailer's pin: its deck,
 * its ramps, and the rim under its edge.
 *
 * @param size how big it is
 */
record DeckLines(FifthWheelSize size) {

    /** Its right edge from its front back to where its ramp begins, as shares of its width there and its length. */
    private static final double[][] EDGE = {{0.038, 0.999}, {0.18, 0.98}, {0.36, 0.915}, {0.54, 0.805}, {0.69, 0.65},
            {0.81, 0.47}, {0.91, 0.28}, {0.97, 0.13}, {1, -0.03}, {1, -0.16}, {0.975, -0.30}, {0.915, -0.455},
            {0.84, -0.60}, {0.804, -0.71}};
    /** How wide it is without its ears, as a share of what it is with them. */
    private static final double BODY = 0.921;
    /** How far round the slot is that the pin comes to rest in, how far ahead of it its middle is. */
    private static final double SLOT = 4;
    private static final double ON = 0.9;
    /** Where its throat begins to open, how much of its length its ramps' ends are drawn in at, and how much its end. */
    private static final double OPENS = -12.6;
    private static final double CORNER = 2;
    private static final double IN = 0.92;
    private static final int STEPS = 16;

    /** Its right edge, from its front back to its ramp. */
    List<Spot> edge() {
        final List<Spot> all = new ArrayList<>();
        for (final double[] at : EDGE) {
            all.add(new Spot(at[0] * BODY * size.over() / 2, at[1] * size.ahead()));
        }
        return all;
    }

    /** How far behind the pin its ramps begin. */
    double hinge() {
        return edge().getLast().v();
    }

    /** How far out its throat's right side is, {@code along} ahead of the pin. */
    double throat(final double along) {
        return SLOT + Math.max(0, OPENS - along) * Math.tan(Math.toRadians(size.throat() / 2));
    }

    /** Where that begins to open. */
    Spot opening() {
        return new Spot(SLOT, OPENS);
    }

    /** Its deck, as far back as its ramps. */
    List<Spot> deck() {
        final List<Spot> right = edge().reversed();
        final List<Spot> all = new ArrayList<>(right);
        right.reversed().forEach(s -> all.add(other(s)));
        all.add(new Spot(-throat(hinge()), hinge()));
        all.add(other(opening()));
        for (int k = 0; k <= STEPS; k++) {
            final double angle = Math.PI * (1 - (double) k / STEPS);
            all.add(new Spot(SLOT * Math.cos(angle), ON + SLOT * Math.sin(angle)));
        }
        all.add(opening());
        all.add(new Spot(throat(hinge()), hinge()));
        return all;
    }

    /** Its ramp on the {@code side}, drawn in its own slope from where it begins. */
    List<Spot> ramp(final int side) {
        final double far = edge().getLast().u();
        final double end = far * IN;
        final double length = (hinge() + size.behind()) / Math.cos(Math.toRadians(size.slope()));
        final double near = throat(-size.behind());
        final List<Spot> right = List.of(new Spot(throat(hinge()), 0), new Spot(near, CORNER - length),
                new Spot(near + CORNER, -length), new Spot(end - CORNER, -length), new Spot(end, CORNER - length),
                new Spot(far, 0));
        return side > 0 ? right : right.reversed().stream().map(this::other).toList();
    }

    /** The rim under its edge on the {@code side}, ahead of the ears or behind them, those {@code clear} long. */
    List<Spot> rim(final int side, final boolean front, final double clear) {
        final List<Spot> edge = edge();
        final List<Spot> outside = new ArrayList<>();
        final List<Spot> inside = new ArrayList<>();
        for (int k = 0; k < edge.size(); k++) {
            if (front ? edge.get(k).v() >= clear : edge.get(k).v() <= -clear) {
                final Spot way = edge.get(Math.max(0, k - 1)).to(edge.get(Math.min(edge.size() - 1, k + 1)));
                final double length = Math.hypot(way.u(), way.v());
                outside.add(edge.get(k));
                inside.add(new Spot(edge.get(k).u() + size.rib() * way.v() / length, edge.get(k).v()
                        - size.rib() * way.u() / length));
            }
        }
        final List<Spot> all = new ArrayList<>(outside.reversed());
        all.addAll(inside);
        return side > 0 ? all : all.reversed().stream().map(this::other).toList();
    }

    private Spot other(final Spot spot) {
        return new Spot(-spot.u(), spot.v());
    }
}
