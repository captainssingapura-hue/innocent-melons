package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.land.Plan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * The cheapest line for one carriageway between two places on its side of the crest. Where it goes, how high and which
 * way it heads are sought together, so that what is found can be driven: it turns no more sharply from one step to the
 * next than a bend allows, and rises no more than its slope. It goes by steps of some 60 m and is settled afterwards.
 *
 * @param country the land
 * @param plan    how high the road is to be by the crest, kept to loosely
 * @param side    one to the north of the crest, less one to the south
 */
record Search(Country country, Plan plan, int side) {

    private static final double CELL = 30;
    private static final double RISE = 3;
    private static final double LOWEST = 2_850;
    private static final int HEIGHTS = 320;
    /** The ways a step may head, from east round by north. */
    private static final int[][] STEPS = {{2, 0}, {4, 2}, {2, 2}, {2, 4}, {0, 2}, {-2, 4}, {-2, 2}, {-4, 2}, {-2, 0},
        {-4, -2}, {-2, -2}, {-2, -4}, {0, -2}, {2, -4}, {2, -2}, {4, -2}};
    private static final int WAYS = STEPS.length;
    private static final double LONG = 100;
    /** How far from the crest it keeps, and may go; how deep it may be cut in and how high its deck may be. */
    private static final double CLEAR = 5;
    private static final double FARTHEST = 850;
    private static final double DEEPEST = -30;
    private static final double HIGHEST = 190;
    private static final double NEAR = 45;
    private static final double BEYOND = 300;
    /** What a turn costs, in metres. */
    private static final double TURN = 12;
    private static final double CENTI = 100;
    private static final Worth WORTH = new Worth();

    /** A place a line goes by, and how high it is there, in metres. */
    record Spot(double x, double z, double up) {
    }

    /** The land in cells: how high each is, where by the crest, and whether a line may go there. */
    private record Grid(double x0, double z0, int wide, int deep, float[] ground, float[] along, float[] off) {

        double x(final int cell) {
            return x0 + cell / deep * CELL;
        }

        double z(final int cell) {
            return z0 + cell % deep * CELL;
        }

        double far(final int cell, final Spot spot) {
            return Math.hypot(x(cell) - spot.x(), z(cell) - spot.z());
        }
    }

    /**
     * From {@code from}, heading about {@code first}, to {@code to}, heading {@code way}: degrees from along the map.
     */
    List<Spot> found(final Spot from, final double first, final double widely, final Spot to, final double way) {
        final Grid grid = grid(from, to);
        final float[] cost = new float[grid.ground().length * WAYS * HEIGHTS];
        Arrays.fill(cost, Float.MAX_VALUE);
        final int[] came = new int[cost.length];
        final PriorityQueue<long[]> next = new PriorityQueue<>((one, other) -> Long.compare(one[0], other[0]));
        final int begun = nearest(grid, from);
        for (int k = 0; k < WAYS; k++) {
            if (Math.abs(Math.IEEEremainder(heads(k) - first, 360)) <= widely) {
                final int state = (begun * WAYS + k) * HEIGHTS + level(from.up());
                cost[state] = 0;
                came[state] = -1;
                next.add(new long[] {0, state});
            }
        }
        while (!next.isEmpty()) {
            final long[] top = next.poll();
            final int state = (int) top[1];
            final int cell = state / HEIGHTS / WAYS;
            if (top[0] > asked(cost[state] + grid.far(cell, to)) + 1) {
                continue;
            }
            if (arrived(grid, state, to, way)) {
                return back(grid, came, state, from, to);
            }
            for (int turn = -1; turn <= 1; turn++) {
                stepped(grid, cost, came, next, state, turn, to);
            }
        }
        throw new IllegalStateException("no line goes from " + from + " to " + to);
    }

    private double heads(final int way) {
        return Math.toDegrees(Math.atan2(STEPS[way][0], STEPS[way][1]));
    }

    private long asked(final double cost) {
        return (long) (cost * CENTI);
    }

    private int level(final double up) {
        return (int) Math.round((up - LOWEST) / RISE);
    }

    private Grid grid(final Spot from, final Spot to) {
        // all round the crest between the two, which may bow a long way out from the straight line
        final double first = country.near(from.x(), from.z()).along();
        final double last = country.near(to.x(), to.z()).along();
        final var between = country.crest().stops().stream().filter(stop -> stop.gone() >= Math.min(first, last) && stop
                .gone() <= Math.max(first, last)).map(stop -> stop.at()).toList();
        final double room = FARTHEST + BEYOND;
        final double x0 = between.stream().mapToDouble(at -> at.x()).min().orElseThrow() - BEYOND;
        final double z0 = between.stream().mapToDouble(at -> at.z()).min().orElseThrow() - room;
        final int wide = (int) ((between.stream().mapToDouble(at -> at.x()).max().orElseThrow() + BEYOND - x0) / CELL)
                + 1;
        final int deep = (int) ((between.stream().mapToDouble(at -> at.z()).max().orElseThrow() + room - z0) / CELL)
                + 1;
        final Grid grid = new Grid(x0, z0, wide, deep, new float[wide * deep], new float[wide * deep], new float[wide
                * deep]);
        for (int cell = 0; cell < wide * deep; cell++) {
            final Country.Near near = country.near(grid.x(cell), grid.z(cell));
            grid.ground()[cell] = (float) country.ground(grid.x(cell), grid.z(cell));
            grid.along()[cell] = (float) near.along();
            grid.off()[cell] = (float) (side * near.off());
        }
        return grid;
    }

    private boolean may(final Grid grid, final int cell) {
        return grid.off()[cell] >= CLEAR && grid.off()[cell] <= FARTHEST;
    }

    private int nearest(final Grid grid, final Spot spot) {
        int best = -1;
        for (int cell = 0; cell < grid.ground().length; cell++) {
            if (may(grid, cell) && (best < 0 || grid.far(cell, spot) < grid.far(best, spot))) {
                best = cell;
            }
        }
        return best;
    }

    private boolean arrived(final Grid grid, final int state, final Spot to, final double way) {
        return grid.far(state / HEIGHTS / WAYS, to) <= NEAR && Math.abs(Math.IEEEremainder(heads(state / HEIGHTS % WAYS)
                - way, 360)) <= 20 && Math.abs(state % HEIGHTS - level(to.up())) <= 1;
    }

    /** One step on from {@code state}, turned so many ways round, to each height it can come to by then. */
    private void stepped(final Grid grid, final float[] cost, final int[] came, final PriorityQueue<long[]> next,
                         final int state, final int turn, final Spot to) {
        final int cell = state / HEIGHTS / WAYS;
        final int heads = Math.floorMod(state / HEIGHTS % WAYS + turn, WAYS);
        final int i = cell / grid.deep() + STEPS[heads][0];
        final int j = cell % grid.deep() + STEPS[heads][1];
        if (i < 0 || j < 0 || i >= grid.wide() || j >= grid.deep()) {
            return;
        }
        final int there = i * grid.deep() + j;
        if (!may(grid, there)) {
            return;
        }
        final int between = (cell / grid.deep() + STEPS[heads][0] / 2) * grid.deep() + cell % grid.deep()
                + STEPS[heads][1] / 2;
        final double length = CELL * Math.hypot(STEPS[heads][0], STEPS[heads][1]);
        final int most = length > LONG ? 2 : 1;
        final int from = state % HEIGHTS;
        for (int by = Math.max(-most, -from); by <= Math.min(most, HEIGHTS - 1 - from); by++) {
            final double up = LOWEST + RISE * (from + by);
            final double over = up - grid.ground()[there];
            final double middle = up - RISE * by / 2 - grid.ground()[between];
            if (Math.min(over, middle) < DEEPEST || over > HIGHEST) {
                continue;
            }
            final double planned = plan.metres(grid.along()[there]).orElse(up);
            final double each = (WORTH.over(over) + WORTH.over(middle)) / 2 + WORTH.off(grid.off()[there])
                    + WORTH.planned(up - planned);
            final float all = (float) (cost[state] + length * each + (turn == 0 ? 0 : TURN));
            final int reached = (there * WAYS + heads) * HEIGHTS + from + by;
            if (all < cost[reached] - 0.01f) {
                cost[reached] = all;
                came[reached] = state;
                next.add(new long[] {asked(all + grid.far(there, to)), reached});
            }
        }
    }

    private List<Spot> back(final Grid grid, final int[] came, final int end, final Spot from, final Spot to) {
        final List<Spot> line = new ArrayList<>(List.of(to));
        for (int state = came[end]; came[state] >= 0; state = came[state]) {
            final int cell = state / HEIGHTS / WAYS;
            line.add(new Spot(grid.x(cell), grid.z(cell), LOWEST + RISE * (state % HEIGHTS)));
        }
        line.add(from);
        Collections.reverse(line);
        return line;
    }
}
