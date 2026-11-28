package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;

/**
 * Things in the index by their compositions, one to each level: a question of a fineness is answered from the blocks
 * each thing has at that fineness, and from nothing finer or coarser. It is asked from the top down: what the
 * coarsest blocks name is asked again a level finer, and so on to the level asked, stopping wherever nothing is
 * named. A thing's coarsest composition is made as it is entered; each finer one is made only when a question first
 * comes down to that thing at that level, and kept.
 *
 * <p>It names things whose blocks are met, and says nothing of whether the thing itself is: blocks cover a thing and
 * may take up more than it does.
 */
public final class Levelled {

    /** How much of a cell's size is left off each face of it when a cell is asked about, so its neighbours are not. */
    private static final double WITHIN = 1e-6;

    private final Mesh mesh;
    private final List<Index> levels = new ArrayList<>();
    private final List<Set<String>> made = new ArrayList<>();
    private final Map<String, Composed> things = new TreeMap<>();

    /** Nothing entered, on {@code mesh}'s levels. */
    public Levelled(final Mesh mesh) {
        this.mesh = mesh;
        for (int level = 0; level <= mesh.finest(); level++) {
            levels.add(new Index(mesh));
            made.add(new HashSet<>());
        }
    }

    /** {@code thing} entered, by its coarsest composition for now. */
    public Levelled entered(final Composed thing) {
        things.put(thing.name(), thing);
        make(thing.name(), 0);
        return this;
    }

    /** The one question: in the cell of {@code size} that {@code spot} is in, over {@code when}, what is there. */
    public SortedSet<String> at(final Spot spot, final double size, final While when) {
        final int level = mesh.level(size);
        final Bounds cell = mesh.bounds(mesh.cell(level, spot));
        final double off = mesh.size(level) * WITHIN;
        return within(new Bounds(cell.least().plus(new Spot(off, off, off)),
                cell.most().minus(new Spot(off, off, off))), level, when);
    }

    /** What has a block of {@code level} anywhere in {@code where} over {@code when}, asked from the top down. */
    public SortedSet<String> within(final Bounds where, final int level, final While when) {
        SortedSet<String> found = levels.get(0).within(where, when);
        for (int finer = 1; finer <= level && !found.isEmpty(); finer++) {
            for (final String name : found) {
                make(name, finer);
            }
            final SortedSet<String> named = levels.get(finer).within(where, when);
            named.retainAll(found);
            found = named;
        }
        return found;
    }

    /** How many things have their composition of {@code level} made. */
    public int made(final int level) {
        return made.get(level).size();
    }

    /** How many things are entered. */
    public int things() {
        return things.size();
    }

    /** Its levels. */
    public Mesh mesh() {
        return mesh;
    }

    private void make(final String name, final int level) {
        if (made.get(level).add(name)) {
            for (final Bounds block : things.get(name).blocks(mesh.size(level))) {
                levels.get(level).entered(name, block);
            }
        }
    }
}
