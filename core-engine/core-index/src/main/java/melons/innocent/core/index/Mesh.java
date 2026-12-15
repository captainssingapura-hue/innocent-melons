package melons.innocent.core.index;

import melons.innocent.core.motion.Spot;

/**
 * The levels of the index: the top a cube so many centimetres a side, a kilometre unless said, and each level below
 * it so many times finer each way, half unless said, so every finer cell lies wholly in one coarser one. Stepping by
 * ten, the levels are a kilometre, a hundred metres, ten metres and a metre. Cells are counted from the world's
 * middle, a cell's corner at whole multiples of its side.
 *
 * @param top    how big a cell of the top level is, in centimetres
 * @param finest the finest level there is
 * @param step   how many cells of a level lie along one of the level above
 */
public record Mesh(double top, int finest, int step) {

    /** A kilometre at the top, and twenty levels under it each half the last, the finest under a millimetre. */
    public Mesh() {
        this(100_000, 20);
    }

    /** Each level half the one above. */
    public Mesh(final double top, final int finest) {
        this(top, finest, 2);
    }

    public Mesh {
        if (!(top > 0) || finest < 0 || step < 2) {
            throw new IllegalArgumentException("a top some way across, levels under it, each finer: " + top + ", "
                    + finest + ", " + step);
        }
    }

    /** How big a cell of {@code level} is. */
    public double size(final int level) {
        double size = top;
        for (int down = 0; down < level; down++) {
            size /= step;
        }
        return size;
    }

    /** The finest level whose cell is as big as {@code size}: where a thing that big is entered. */
    public int level(final double size) {
        int level = 0;
        while (level < finest && size(level + 1) >= size) {
            level++;
        }
        return level;
    }

    /** The cell of {@code level} that {@code spot} is in. */
    public Cell cell(final int level, final Spot spot) {
        final double size = size(level);
        return new Cell(level, (long) Math.floor(spot.across() / size), (long) Math.floor(spot.up() / size),
                (long) Math.floor(spot.along() / size));
    }

    /** The cell of the level above that {@code cell} lies in. */
    public Cell parent(final Cell cell) {
        return new Cell(cell.level() - 1, Math.floorDiv(cell.across(), (long) step),
                Math.floorDiv(cell.up(), (long) step), Math.floorDiv(cell.along(), (long) step));
    }

    /** The box a cell is. */
    public Bounds bounds(final Cell cell) {
        final double size = size(cell.level());
        final Spot least = new Spot(cell.across() * size, cell.up() * size, cell.along() * size);
        return new Bounds(least, least.plus(new Spot(size, size, size)));
    }
}
