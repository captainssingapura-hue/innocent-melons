package melons.innocent.grounds.core.lakes;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * A lake as a part of the land's shape: its shore as it is mapped, its water level at the one height the land has
 * there, and under it a bed. What is measured from above is the water's top, so the bed is worked out: the valley's
 * sides run on down under the water ({@link Sides}), and are filled with what the streams bring until the lake is no
 * deeper than it is known to be. Outside, the land comes down to the water at the very shore, and stands a little over
 * it all round for some metres, or the water would not stay in. Worked out once; asking it is then a few reads.
 */
public final class Basin {

    /** How far apart its points are, or as many of them each way at most, where it is large. */
    private static final double APART = 400;
    private static final int MOST = 500;
    /** How far from the shore the land is as it was, where it is higher than the bank and where it is lower. */
    private static final double UP = 3_000;
    private static final double DOWN = 6_000;
    /** How much the bank goes up at the shore, for a way out, and how far out it goes on doing so. */
    private static final double BANK = 0.07;
    private static final double BANKED = 1_500;
    /** How far from the shore water is level for certain, where the lake is wide enough to have any there. */
    private static final double OPEN = 2_500;
    /** How far apart the corners of the water's pieces are, in points, and how far under the bank they go. */
    private static final int PIECE = 3;

    private final double west;
    private final double south;
    private final double apart;
    private final int columns;
    private final int rows;
    /** At each point how far it is within the shore, less than nothing outside; and how deep. */
    private final float[] within;
    private final float[] deep;
    private final double level;
    /** How fast it goes down from the shore at the most, for a way in. */
    private final double steepest;

    /** The lake with {@code shore}, {@code deepest} deep, in land as high as {@code high} says it was measured. */
    public Basin(final Shore shore, final double deepest, final DoubleBinaryOperator high) {
        final double[] across = shore.corners().stream().mapToDouble(Spot::across).toArray();
        final double[] along = shore.corners().stream().mapToDouble(Spot::along).toArray();
        this.west = Arrays.stream(across).min().orElseThrow() - DOWN;
        this.south = Arrays.stream(along).min().orElseThrow() - DOWN;
        final double wide = Arrays.stream(across).max().orElseThrow() + DOWN - west;
        final double far = Arrays.stream(along).max().orElseThrow() + DOWN - south;
        this.apart = Math.max(APART, Math.max(wide, far) / MOST);
        this.columns = (int) Math.ceil(wide / apart) + 2;
        this.rows = (int) Math.ceil(far / apart) + 2;
        this.within = new float[columns * rows];
        for (int at = 0; at < within.length; at++) {
            within[at] = (float) shore.within(across(at), along(at));
        }
        this.level = level(high);
        this.deep = filled(new Sides(shore, level, high), deepest);
        double most = 0;
        for (int at = 0; at < deep.length; at++) {
            most = within[at] > apart ? Math.max(most, deep[at] / within[at]) : most;
        }
        this.steepest = most;
    }

    private double across(final int at) {
        return west + at % columns * apart;
    }

    private double along(final int at) {
        return south + at / columns * apart;
    }

    /** How high the land is as measured at the middle one of its points well out on the water. */
    private double level(final DoubleBinaryOperator high) {
        double most = 0;
        for (final float one : within) {
            most = Math.max(most, one);
        }
        final double open = Math.min(OPEN, most / 2);
        final List<Double> all = new ArrayList<>();
        for (int at = 0; at < within.length; at++) {
            if (within[at] > open) {
                all.add(high.applyAsDouble(across(at), along(at)));
            }
        }
        all.sort(null);
        return all.get(all.size() / 2);
    }

    /**
     * How deep each point is, the sides' figure held under a floor it nears and never reaches, which is where the
     * deepest comes to {@code deepest}. Where the sides do not go down so far, all is deeper by as much as it takes.
     */
    private float[] filled(final Sides sides, final double deepest) {
        final double[] free = new double[within.length];
        double most = 0;
        for (int at = 0; at < free.length; at++) {
            free[at] = within[at] > 0 ? sides.deep(across(at), along(at)) : 0;
            most = Math.max(most, free[at]);
        }
        double less = deepest;
        double more = deepest * 1_000;
        for (int halved = 0; halved < 60; halved++) {
            final double floor = (less + more) / 2;
            if (under(most, floor) < deepest) {
                less = floor;
            } else {
                more = floor;
            }
        }
        final double times = most > deepest ? 1 : deepest / most;
        final float[] depths = new float[free.length];
        for (int at = 0; at < depths.length; at++) {
            depths[at] = (float) (most > deepest ? under(free[at], more) : free[at] * times);
        }
        return depths;
    }

    private double under(final double free, final double floor) {
        return floor * (1 - StrictMath.exp(-free / floor));
    }

    /** How high its water stands. */
    public double level() {
        return level;
    }

    /** How much water it holds, in cubic centimetres. */
    public double volume() {
        double sum = 0;
        for (final float one : deep) {
            sum += one;
        }
        return sum * apart * apart;
    }

    /** How deep the water is at a spot; nothing, outside. */
    public double deep(final double across, final double along) {
        if (!near(across, along)) {
            return 0;
        }
        // its points are some way apart: held so that it is nothing at the very shore, and not only at the points there
        return Math.clamp(between(within, across, along) * steepest, 0, between(deep, across, along));
    }

    /** How far within its shore a spot is; less than nothing outside, as far off as it bears on the land. */
    public double within(final double across, final double along) {
        return near(across, along) ? Math.max(-DOWN, between(within, across, along)) : -DOWN;
    }

    /** Whether a spot is where the lake may bear on the land's shape. */
    boolean near(final double across, final double along) {
        return across >= west && along >= south && across < west + (columns - 1) * apart && along < south + (rows - 1)
                * apart;
    }

    /** How high the land is at a spot, where it was measured to be {@code was}. */
    public double high(final double across, final double along, final double was) {
        final double in = within(across, along);
        if (in >= 0) {
            return level - deep(across, along);
        }
        final double bank = level + BANK * Math.min(-in, BANKED);
        return bank + (was - bank) * (was > bank ? eased(-in / UP) : eased((-in - BANKED) / (DOWN - BANKED)));
    }

    private double eased(final double share) {
        final double held = Math.clamp(share, 0, 1);
        return held * held * (3 - 2 * held);
    }

    private double between(final float[] points, final double across, final double along) {
        final double x = (across - west) / apart;
        final double z = (along - south) / apart;
        final int at = (int) z * columns + (int) x;
        final double s = x - (int) x;
        final double t = z - (int) z;
        return (1 - t) * ((1 - s) * points[at] + s * points[at + 1]) + t * ((1 - s) * points[at + columns] + s
                * points[at + columns + 1]);
    }

    /** Its water's top: level, in square pieces that go a little way under the bank, so its edge is the land's. */
    public Still.Lying water() {
        final List<Still.Wet> pieces = new ArrayList<>();
        for (int row = 0; row + PIECE < rows; row += PIECE) {
            for (int column = 0; column + PIECE < columns; column += PIECE) {
                final int at = row * columns + column;
                final List<Integer> corners = List.of(at, at + PIECE, at + PIECE * (columns + 1), at + PIECE * columns);
                if (corners.stream().anyMatch(corner -> within[corner] > -apart)) {
                    pieces.add(new Still.Wet(corners.stream().map(corner -> new Spot(across(corner), level, along(
                            corner))).toList(), corners.stream().map(corner -> (double) deep[corner]).toList()));
                }
            }
        }
        return new Still.Lying(new Spot(across(0) + columns / 2 * apart, level, along(0) + rows / 2 * apart), pieces);
    }
}
