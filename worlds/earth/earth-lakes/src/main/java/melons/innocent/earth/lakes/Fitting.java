package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Lakes brought from a rough map to the land. The water of most is level in the heights, so it is the level ground
 * where the map has the lake, up to where that ends. Of a few the heights are those of the bed: their level is that of
 * the land along the shore the map has, where it is not known, and the water is what is lowest. Either is as large as it
 * is known to be, or else as the map has it.
 *
 * @param relief how high the Earth is
 * @param known  what else is known of the lakes
 */
record Fitting(Relief relief, Matching known) {

    /** The map is no more than so many cells off. */
    private static final int OFF = 6;
    /** Where the bed is what is known, no more than so many are looked at beyond the map's shore. */
    private static final int BEYOND = 2;
    /** So much of the lake on the map is level, or its level is not that of the water. */
    private static final double LEVEL = 0.35;
    /** So much of the shore is no higher than the water, the rest higher, for a cell of it is partly land. */
    private static final double LOW = 0.1;

    /** One lake brought to the land; nothing, for one too small to have a cell. */
    Optional<Lake> of(final Outline outline) {
        final Patch drawn = new Drawn(outline).patch(OFF + 1);
        if (drawn.cells().isEmpty()) {
            return Optional.empty();
        }
        // how large a dry one is, and how high, is as good on the map
        final Optional<Known> its = outline.kind() == Outline.Kind.DRY ? Optional.empty() : known.of(drawn);
        final double km = its.map(Known::km).orElseGet(drawn::km);
        final double[] metres = metres(drawn);
        final Patch near = drawn.grown(OFF);
        final BitSet still = still(near, metres);
        final double level = level(drawn.grown(BEYOND), still, metres);
        final BitSet water = level(drawn, near, still, metres, level);
        if (drawn.with(water).km() >= LEVEL * Math.min(km, drawn.km())) {
            // where part of the bed is known, it is under the water
            water.or(lower(drawn.grown(1), metres, level));
            return Optional.of(lake(outline, level, false, outline.kind() == Outline.Kind.LAKE || outline.kind()
                    == Outline.Kind.RESERVOIR ? shored(drawn, water, km, metres, level) : drawn.with(water)));
        }
        // where the bed is what is known, the water is what is lowest there
        return Optional.of(lake(outline, its.filter(Known::measured).map(Known::level).orElseGet(() -> shore(drawn,
                metres)), true, new Filling(km).of(new BitSet(), drawn.grown(BEYOND), cell -> metres[cell])));
    }

    /** With the cells that are partly shore and so not level, those nearest to its level first. */
    private Patch shored(final Patch drawn, final BitSet water, final double km, final double[] metres,
                         final double level) {
        final Patch round = drawn.with(water).grown(1);
        round.cells().and(drawn.grown(BEYOND).cells());
        round.cells().or(water);
        return new Filling(km).of(water, round, cell -> Math.abs(metres[cell] - level));
    }

    private double[] metres(final Patch patch) {
        final double[] metres = new double[patch.rows() * patch.columns()];
        for (int cell = 0; cell < metres.length; cell++) {
            final Spot spot = patch.middle(cell / patch.columns(), cell % patch.columns());
            // the heights are whole metres; read back at a cell's middle, off by what is lost in reckoning
            metres[cell] = Math.rint(2 * relief.metres(spot.north(), spot.east(), 0)) / 2;
        }
        return metres;
    }

    /** The cells as high as at least two of the four beside them. */
    private BitSet still(final Patch near, final double[] metres) {
        final BitSet still = new BitSet(metres.length);
        near.cells().stream().filter(cell -> Arrays.stream(beside(near, cell)).filter(one -> metres[one]
                == metres[cell]).count() >= 2).forEach(still::set);
        return still;
    }

    private int[] beside(final Patch patch, final int cell) {
        return new int[]{cell - patch.columns(), cell - 1, cell + 1, cell + patch.columns()};
    }

    /** The height most of the still cells have. */
    private double level(final Patch among, final BitSet still, final double[] metres) {
        final Map<Double, Integer> many = new HashMap<>();
        among.cells().stream().filter(still::get).forEach(cell -> many.merge(metres[cell], 1, Integer::sum));
        return many.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(Double.NaN);
    }

    /** All the ground at a level that hangs together with what of it is in the lake on the map. */
    private BitSet level(final Patch drawn, final Patch near, final BitSet still, final double[] metres,
                         final double level) {
        final BitSet water = new BitSet(metres.length);
        final Deque<Integer> next = new ArrayDeque<>();
        drawn.cells().stream().filter(cell -> still.get(cell) && metres[cell] == level).forEach(cell -> {
            water.set(cell);
            next.add(cell);
        });
        while (!next.isEmpty()) {
            for (final int one : beside(near, next.remove())) {
                if (near.cells().get(one) && metres[one] == level && !water.get(one)) {
                    water.set(one);
                    if (still.get(one)) {
                        next.add(one);
                    }
                }
            }
        }
        return water;
    }

    private BitSet lower(final Patch among, final double[] metres, final double level) {
        final BitSet lower = new BitSet(metres.length);
        among.cells().stream().filter(cell -> metres[cell] < level).forEach(lower::set);
        return lower;
    }

    /** How high the water is, by how high the land is along the map's shore. */
    private double shore(final Patch drawn, final double[] metres) {
        final double[] along = drawn.cells().stream().filter(cell -> Arrays.stream(beside(drawn, cell)).anyMatch(one ->
                !drawn.cells().get(one))).mapToDouble(cell -> metres[cell]).sorted().toArray();
        return along[(int) (LOW * along.length)];
    }

    private Lake lake(final Outline outline, final double level, final boolean bed, final Patch water) {
        return new Lake(outline.name(), outline.kind(), level, bed, water.km(), middle(water), water);
    }

    /** The cell of it nearest to the middle of all of them, which may itself be on land. */
    private Spot middle(final Patch water) {
        final int columns = water.columns();
        final double row = water.cells().stream().mapToDouble(cell -> cell / columns).average().orElseThrow();
        final double column = water.cells().stream().mapToDouble(cell -> cell % columns).average().orElseThrow();
        int best = water.cells().nextSetBit(0);
        for (int cell = best; cell >= 0; cell = water.cells().nextSetBit(cell + 1)) {
            if (Math.hypot(cell / columns - row, cell % columns - column) < Math.hypot(best / columns - row, best
                    % columns - column)) {
                best = cell;
            }
        }
        return water.middle(best / columns, best % columns);
    }
}
