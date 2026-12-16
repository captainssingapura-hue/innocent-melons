package melons.innocent.demos.town;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/** The cells space is told apart into, of any size, counted from the town's middle. */
record Cells() {

    /** Every cell of {@code size} that {@code box} reaches into, each as a box. */
    List<Bounds> cells(final Bounds box, final double size) {
        final List<Bounds> cells = new ArrayList<>();
        for (double across = begins(box.least().across(), size); across <= box.most().across(); across += size) {
            for (double up = begins(box.least().up(), size); up <= box.most().up(); up += size) {
                for (double along = begins(box.least().along(), size); along <= box.most().along(); along += size) {
                    final Spot least = new Spot(across, up, along);
                    cells.add(new Bounds(least, least.plus(new Spot(size, size, size))));
                }
            }
        }
        return cells;
    }

    private double begins(final double at, final double size) {
        return Math.floor(at / size) * size;
    }
}
