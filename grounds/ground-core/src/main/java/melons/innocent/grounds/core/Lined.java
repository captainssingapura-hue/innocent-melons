package melons.innocent.grounds.core;

import com.example.fxsuite.math.graph.Directed;
import com.example.fxsuite.math.graph.Graph;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * A surface over a box's footprint, its points in rows as near {@code apart} from each other as divides the footprint
 * evenly, each as high as {@code high} says of where it is: the graph of them and of the lines along and across.
 */
record Lined(Bounds over, double apart, DoubleBinaryOperator high) {

    Surface surface() {
        final Spot size = over.most().minus(over.least());
        final int columns = Math.max(1, (int) Math.round(size.across() / apart)) + 1;
        final int rows = Math.max(1, (int) Math.round(size.along() / apart)) + 1;
        final double wide = size.across() / (columns - 1);
        final double deep = size.along() / (rows - 1);
        final List<Double> highs = new ArrayList<>();
        final List<Corner> corners = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final double across = over.least().across() + column * wide;
                final double along = over.least().along() + row * deep;
                highs.add(high.applyAsDouble(across, along));
                corners.add(new Corner("row " + row + " point " + column, new Spot(across, highs.getLast(), along)));
            }
        }
        final List<Directed<Corner, Straight>> lines = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final Corner here = corners.get(row * columns + column);
                if (column + 1 < columns) {
                    lines.add(new Directed<>(here, corners.get(row * columns + column + 1), new Straight()));
                }
                if (row + 1 < rows) {
                    lines.add(new Directed<>(here, corners.get((row + 1) * columns + column), new Straight()));
                }
            }
        }
        return new Surface(new Graph<>(corners, lines), new Lattice(over.least().across(), over.least().along(), wide,
                deep, columns, rows, highs));
    }
}
