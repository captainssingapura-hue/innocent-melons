package melons.innocent.earth.regions.text;

import melons.innocent.earth.regions.Cells;

import java.util.BitSet;
import java.util.List;

/** Cells given to the regions the ways round them shut in, each no more than once. */
final class Filling {

    private final Cells cells;
    /** The edges on the western side of a cell that the way goes along, an odd number of times. */
    private final BitSet west = new BitSet();
    private int top;
    private int bottom;

    /** Those of {@code cells}. */
    Filling(final Cells cells) {
        this.cells = cells;
    }

    /** What the ways round it shut in made the cells of a region, and how many there are. */
    int fill(final int whose, final List<Outline> round) {
        top = cells.rows();
        bottom = 0;
        for (final Outline outline : round) {
            if (outline.sides().isEmpty() || !outline.closed()) {
                throw new IllegalArgumentException("a way round it does not end where it begins");
            }
            outline.walk((way, row, column, beside) -> edge(way, row, column));
        }
        int filled = 0;
        for (int row = top; row < bottom; row++) {
            filled += row(row, whose);
        }
        west.clear();
        return filled;
    }

    private void edge(final Way way, final int row, final int column) {
        if (row < 0 || row > cells.rows() || column < 0 || column > cells.columns()) {
            throw new IllegalArgumentException("a way round it leaves the study");
        }
        if (way.down() != 0) {
            final int along = Math.min(row, row + way.down());
            if (along < 0 || along >= cells.rows()) {
                throw new IllegalArgumentException("a way round it leaves the study");
            }
            west.flip(along * wide() + column);
            top = Math.min(top, along);
            bottom = Math.max(bottom, along + 1);
        }
    }

    /** From each edge the way goes along to the next. */
    private int row(final int row, final int whose) {
        final int begins = row * wide();
        final int ends = begins + wide();
        int filled = 0;
        int in = west.nextSetBit(begins);
        while (in >= 0 && in < ends) {
            final int out = west.nextSetBit(in + 1);
            for (int column = in - begins; column < out - begins; column++) {
                if (cells.of()[row * cells.columns() + column] != 0) {
                    throw new IllegalArgumentException("two regions have the same land");
                }
                cells.of()[row * cells.columns() + column] = (byte) whose;
                filled++;
            }
            in = west.nextSetBit(out + 1);
        }
        return filled;
    }

    /** All regions being filled, that each has beside it what its way says, and the sea made known where it is said. */
    void agreed(final List<Outline> outlines) {
        outlines.forEach(outline -> outline.walk((way, row, column, beside) -> {
            if (beside == Cells.SEA && cells.whose(way.leftRow(row), way.leftColumn(column)) == 0) {
                cells.of()[way.leftRow(row) * cells.columns() + way.leftColumn(column)] = Cells.SEA;
            }
        }));
        outlines.forEach(outline -> outline.walk((way, row, column, beside) -> {
            if (cells.whose(way.leftRow(row), way.leftColumn(column)) != beside) {
                throw new IllegalArgumentException("what is beside one region does not say the same of it");
            }
        }));
    }

    private int wide() {
        return cells.columns() + 1;
    }
}
