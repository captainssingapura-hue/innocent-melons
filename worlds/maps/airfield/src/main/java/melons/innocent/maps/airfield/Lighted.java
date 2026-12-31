package melons.innocent.maps.airfield;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;

/**
 * The lights of a runway from south to north through the middle of a field: white along either edge; across each end
 * green for whoever comes in to it, and red for whoever is about to run off it; and before each end white bars that
 * lead
 * in to it, with a long one a while before.
 *
 * @param far   how long the runway is, in metres
 * @param wide  and how wide
 * @param field how high the field is, in metres
 */
record Lighted(double far, double wide, double field) {

    // in metres
    /** How far apart those along the edges are, how many are laid together, and how far out they are. */
    private static final double APART = 60;
    private static final int TOGETHER = 8;
    private static final double OUT = 1.5;
    private static final double LAMP = 0.5;
    /** How far apart those across an end are, and how far beyond it. */
    private static final double CLOSE = 3;
    private static final double BEYOND = 2;
    /** How far apart the bars before it are, how many, how wide; and which is long, and how wide that is. */
    static final double STEP = 30;
    static final int BARS = 30;
    private static final double BAR = 4;
    private static final int LONG = 10;
    private static final double BROAD = 30;

    Lighted {
        if (!(far > 0 && wide > 0)) {
            throw new IllegalArgumentException("a runway has some size: " + far + ", " + wide);
        }
    }

    private Spot white() {
        return new Spot(1, 0.95, 0.85);
    }

    List<Lights> all() {
        final List<Lights> all = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            edge(side, all);
            end(side, all);
        }
        return all;
    }

    private void edge(final int side, final List<Lights> all) {
        final String called = side < 0 ? "the left edge's lights " : "the right edge's lights ";
        final int many = (int) Math.round(far / APART);
        for (int first = 0; first <= many; first += TOGETHER) {
            final List<Spot> lamps = new ArrayList<>();
            for (int k = first; k <= many && k < first + TOGETHER; k++) {
                lamps.add(new Spot(side * (wide / 2 + OUT), 0, -far / 2 + far * k / many));
            }
            all.add(new Lights(called + (first / TOGETHER + 1), lamps, LAMP, LAMP, white(), field));
        }
    }

    /** At the north end, or on side less one the south. */
    private void end(final int side, final List<Lights> all) {
        final String called = side < 0 ? "the south end's " : "the north end's ";
        final List<Spot> out = new ArrayList<>();
        final List<Spot> in = new ArrayList<>();
        for (double across = -wide / 2; across <= wide / 2; across += CLOSE) {
            out.add(new Spot(across, 0, side * (far / 2 + BEYOND + LAMP)));
            // behind the green ones, as whoever comes in sees them
            in.add(new Spot(across, 0, side * (far / 2 + BEYOND)));
        }
        all.add(new Lights(called + "green lights", out, LAMP, LAMP / 2, new Spot(0.1, 1, 0.25), field));
        all.add(new Lights(called + "red lights", in, LAMP, LAMP / 2, new Spot(1, 0.08, 0.05), field));
        final List<Spot> bars = new ArrayList<>();
        for (int k = 1; k <= BARS; k++) {
            if (k != LONG) {
                bars.add(new Spot(0, 0, side * (far / 2 + k * STEP)));
            }
        }
        all.add(new Lights(called + "bars", bars, BAR, LAMP, white(), field));
        all.add(new Lights(called + "long bar", List.of(new Spot(0, 0, side * (far / 2 + LONG * STEP))), BROAD, LAMP,
                white(), field));
    }
}
