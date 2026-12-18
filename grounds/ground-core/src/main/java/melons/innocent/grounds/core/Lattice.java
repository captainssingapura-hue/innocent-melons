package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * The points of a surface's graph where they stand in rows: from so far across and along, so far apart each way, so
 * many to a row and so many rows, and how high each is, row after row.
 */
public record Lattice(double across, double along, double wide, double deep, int columns, int rows,
                      List<Double> highs) implements Scalar {

    public Lattice {
        highs = List.copyOf(highs);
        if (columns < 2 || rows < 2 || highs.size() != columns * rows || !(wide > 0 && deep > 0)) {
            throw new IllegalArgumentException("rows of two points at least, a height to each");
        }
    }

    /** How high the point in that column of that row is. */
    public double high(final int column, final int row) {
        return highs.get(Math.clamp(row, 0, rows - 1) * columns + Math.clamp(column, 0, columns - 1));
    }
}
