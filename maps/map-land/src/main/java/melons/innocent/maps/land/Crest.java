package melons.innocent.maps.land;

import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * A land's crest from one place to another: of every way there, the one that goes no lower than it must. Wherever the
 * land between has to dip it crosses at the highest saddle there is, and from a saddle it goes up either side by the
 * steepest way, which is along the crest.
 *
 * <p>The land is let down to from above, its own points one after another, the highest first. Each joins what is there
 * already beside it, the steepest up from it first, and never anything it is joined to some other way. So the way
 * between any two places is there as soon as they are joined, there is only one, and it is the highest.
 */
public final class Crest {

    private static final double METRE = 100;
    private static final int[][] BESIDE = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
    private static final int NONE = -1;

    private final double apart;
    private final int columns;
    private final int rows;
    private final double wide;
    private final double deep;
    /** How high each point is; which two were joined, one time after another; and by way of whom each is. */
    private final float[] high;
    private final List<int[]> joined = new ArrayList<>();
    private final int[] stands;

    public Crest(final Relief land) {
        this.apart = land.apart();
        this.columns = (int) Math.round(land.side() / apart) + 1;
        this.rows = (int) Math.round(land.deep() / apart) + 1;
        this.wide = land.side();
        this.deep = land.deep();
        this.high = new float[columns * rows];
        this.stands = new int[columns * rows];
        IntStream.range(0, rows).parallel().forEach(row -> {
            for (int column = 0; column < columns; column++) {
                high[row * columns + column] = (float) land.high(column * apart - wide / 2, row * apart - deep / 2);
            }
        });
    }

    /** The crest from one place to another, each put on the highest of the land's points so many metres about it. */
    public Course between(final String name, final Course.Point from, final Course.Point to, final double near) {
        final int first = top(from, near);
        final int last = top(to, near);
        Arrays.fill(stands, NONE);
        joined.clear();
        final double lowest = IntStream.range(0, high.length).mapToDouble(point -> high[point]).min().orElseThrow();
        // the bits of a number over nothing are in the order of the numbers, so the highest are sorted first
        final long[] order = LongStream.range(0, high.length).parallel().map(point -> (long) -Float.floatToIntBits(
                (float) (high[(int) point] - lowest)) << Integer.SIZE | point).sorted().toArray();
        for (final long one : order) {
            let((int) one);
            if (stands[first] != NONE && stands[last] != NONE && standing(first) == standing(last)) {
                return new Course(name, way(first, last).stream().map(this::place).toList());
            }
        }
        throw new IllegalStateException("there is no way from " + from + " to " + to);
    }

    private Course.Point place(final int point) {
        return new Course.Point((point % columns * apart - wide / 2) / METRE, (point / columns * apart - deep / 2)
                / METRE);
    }

    private int top(final Course.Point about, final double near) {
        return IntStream.range(0, high.length).filter(point -> place(point).off(about) <= near).boxed().max(
                Comparator.comparingDouble(point -> high[point])).orElseThrow(() -> new IllegalArgumentException(about
                + " is not on the land"));
    }

    /** One more point let in, joined to whatever is there beside it. */
    private void let(final int point) {
        stands[point] = point;
        Arrays.stream(BESIDE).filter(way -> inside(point, way)).sorted(Comparator.comparingDouble(way -> -(high[beside(
                point, way)] - high[point]) / Math.hypot(way[0], way[1]))).mapToInt(way -> beside(point, way)).forEach(
                        other -> {
                    if (stands[other] != NONE && standing(other) != standing(point)) {
                        stands[standing(other)] = standing(point);
                        joined.add(new int[] {point, other});
                    }
                });
    }

    private boolean inside(final int point, final int[] way) {
        final int column = point % columns + way[0];
        final int row = point / columns + way[1];
        return column >= 0 && row >= 0 && column < columns && row < rows;
    }

    private int beside(final int point, final int[] way) {
        return point + way[0] + way[1] * columns;
    }

    private int standing(final int point) {
        int at = point;
        while (stands[at] != at) {
            stands[at] = stands[stands[at]];
            at = stands[at];
        }
        return at;
    }

    /** The only way there is from one point to another along what is joined. */
    private List<Integer> way(final int first, final int last) {
        final int[] newest = new int[high.length];
        Arrays.fill(newest, NONE);
        final int[] before = new int[2 * joined.size()];
        for (int k = 0; k < before.length; k++) {
            final int from = joined.get(k / 2)[k % 2];
            before[k] = newest[from];
            newest[from] = k;
        }
        final int[] came = new int[high.length];
        Arrays.fill(came, NONE);
        came[last] = last;
        final List<Integer> reached = new ArrayList<>(List.of(last));
        for (int k = 0; came[first] == NONE; k++) {
            for (int one = newest[reached.get(k)]; one != NONE; one = before[one]) {
                final int other = joined.get(one / 2)[1 - one % 2];
                if (came[other] == NONE) {
                    came[other] = reached.get(k);
                    reached.add(other);
                }
            }
        }
        final List<Integer> way = new ArrayList<>(List.of(first));
        while (way.getLast() != last) {
            way.add(came[way.getLast()]);
        }
        return way;
    }
}
