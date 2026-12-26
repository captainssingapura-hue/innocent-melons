package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * The spatial index: what is where, in cells within cells, in space and over the tick. A thing is entered once, at
 * the level its size calls for, in each cell of that level its box overlaps; every cell, at every level, counts what
 * is entered in it or anywhere under it, so a question goes down only where something is, and an empty one stops at
 * the first cell that counts nothing. A mover is entered over the tick, in as many slices of it as keep it from
 * crossing more than a cell of its level in one, each slice marked with the part of the tick it covers.
 *
 * <p>It names things and says nothing of whether one is truly met, which is each thing's own to say. Only cells with
 * something under them are kept. Names come back in order, so a question asked twice is answered the same.
 */
public final class Index {

    /** The most slices a tick is cut into for one mover. */
    private static final int MOST_SLICES = 1 << 16;

    /** One entry: a thing's box over a part of the tick, at the level it was entered at. */
    private record Entry(String name, Bounds bounds, While during) {
    }

    /** Where an entry was put: so it can be taken out again. */
    private record Put(Cell cell, Entry entry) {
    }

    private final Mesh mesh;
    private final Map<Cell, List<Entry>> held = new HashMap<>();
    private final Map<Cell, Integer> under = new HashMap<>();
    private final Map<String, List<Put>> puts = new HashMap<>();
    private long looked;

    /** An empty index on {@code mesh}'s levels. */
    public Index(final Mesh mesh) {
        this.mesh = mesh;
    }

    /** An empty index, a kilometre at the top. */
    public Index() {
        this(new Mesh());
    }

    /** {@code name}, at rest, its box {@code bounds}: there all the while. */
    public Index entered(final String name, final Bounds bounds) {
        put(new Entry(name, bounds, new While()));
        return this;
    }

    /**
     * {@code name}, going from {@code from} to {@code to} over the tick: in one slice of the tick if it crosses no more
     * than a cell of its level in it, else in as many halvings as keep it to a cell in each.
     */
    public Index moved(final String name, final Bounds from, final Bounds to) {
        final double size = mesh.size(mesh.level(Math.max(from.size(), to.size())));
        final double travel = to.middle().minus(from.middle()).length();
        int slices = 1;
        while (travel / slices > size && slices < MOST_SLICES) {
            slices *= 2;
        }
        for (int slice = 0; slice < slices; slice++) {
            final double begins = (double) slice / slices;
            final double ends = (double) (slice + 1) / slices;
            put(new Entry(name, from.toward(to, begins).and(from.toward(to, ends)), new While(begins, ends)));
        }
        return this;
    }

    /** {@code name} taken out, wherever it was entered. */
    public Index left(final String name) {
        for (final Put put : puts.getOrDefault(name, List.of())) {
            final List<Entry> here = held.get(put.cell());
            here.remove(put.entry());
            if (here.isEmpty()) {
                held.remove(put.cell());
            }
            Cell cell = put.cell();
            while (true) {
                final int left = under.get(cell) - 1;
                if (left == 0) {
                    under.remove(cell);
                } else {
                    under.put(cell, left);
                }
                if (cell.level() == 0) {
                    break;
                }
                cell = mesh.parent(cell);
            }
        }
        puts.remove(name);
        return this;
    }

    /** The one question: in the cell of {@code size} that {@code spot} is in, over {@code when}, what is there. */
    public SortedSet<String> at(final Spot spot, final double size, final While when) {
        return within(mesh.bounds(mesh.cell(mesh.level(size), spot)), when);
    }

    /** What is anywhere in {@code where} over {@code when}: gone down into only where something is. */
    public SortedSet<String> within(final Bounds where, final While when) {
        looked = 0;
        final SortedSet<String> found = new TreeSet<>();
        for (final Cell top : covered(0, where)) {
            visit(top, where, when, found);
        }
        return found;
    }

    /** Everything that shares a cell in space and a part of the tick with what {@code name} was entered as. */
    public SortedSet<String> met(final String name) {
        final SortedSet<String> met = new TreeSet<>();
        long all = 0;
        for (final Put put : puts.getOrDefault(name, List.of())) {
            met.addAll(within(put.entry().bounds(), put.entry().during()));
            all += looked;
        }
        looked = all;
        met.remove(name);
        return met;
    }

    /** How many cells the last question looked at. */
    public long looked() {
        return looked;
    }

    /** How many cells are kept: those with something under them. */
    public int kept() {
        return under.size();
    }

    private void visit(final Cell cell, final Bounds where, final While when, final SortedSet<String> found) {
        looked++;
        final int count = under.getOrDefault(cell, 0);
        if (count == 0) {
            return;
        }
        final List<Entry> here = held.getOrDefault(cell, List.of());
        for (final Entry entry : here) {
            if (entry.bounds().overlaps(where) && entry.during().overlaps(when)) {
                found.add(entry.name());
            }
        }
        if (count > here.size() && cell.level() < mesh.finest()) {
            for (final Cell child : under(cell, where)) {
                visit(child, where, when, found);
            }
        }
    }

    private void put(final Entry entry) {
        final List<Put> into = puts.computeIfAbsent(entry.name(), unput -> new ArrayList<>());
        for (final Cell cell : covered(mesh.level(entry.bounds().size()), entry.bounds())) {
            held.computeIfAbsent(cell, empty -> new ArrayList<>()).add(entry);
            into.add(new Put(cell, entry));
            Cell up = cell;
            while (true) {
                under.merge(up, 1, Integer::sum);
                if (up.level() == 0) {
                    break;
                }
                up = mesh.parent(up);
            }
        }
    }

    /** The cells of the level under {@code cell} that lie in it and that {@code where} overlaps. */
    private List<Cell> under(final Cell cell, final Bounds where) {
        final int level = cell.level() + 1;
        final Cell least = mesh.cell(level, where.least());
        final Cell most = mesh.cell(level, where.most());
        final long step = mesh.step();
        final List<Cell> cells = new ArrayList<>();
        for (long a = Math.max(least.across(), cell.across() * step);
                a <= Math.min(most.across(), cell.across() * step + step - 1); a++) {
            for (long u = Math.max(least.up(), cell.up() * step);
                    u <= Math.min(most.up(), cell.up() * step + step - 1); u++) {
                for (long l = Math.max(least.along(), cell.along() * step);
                        l <= Math.min(most.along(), cell.along() * step + step - 1); l++) {
                    cells.add(new Cell(level, a, u, l));
                }
            }
        }
        return cells;
    }

    /** The cells of {@code level} that {@code bounds} overlaps. */
    private List<Cell> covered(final int level, final Bounds bounds) {
        final Cell least = mesh.cell(level, bounds.least());
        final Cell most = mesh.cell(level, bounds.most());
        final List<Cell> cells = new ArrayList<>();
        for (long a = least.across(); a <= most.across(); a++) {
            for (long u = least.up(); u <= most.up(); u++) {
                for (long l = least.along(); l <= most.along(); l++) {
                    cells.add(new Cell(level, a, u, l));
                }
            }
        }
        return cells;
    }
}
