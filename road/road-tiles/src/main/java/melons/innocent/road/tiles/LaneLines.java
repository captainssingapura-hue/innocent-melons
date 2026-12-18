package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Where lines are painted across a road: along the edges of its lanes, gone through from the side it has its own line
 * on, out. Where one lane closes as another opens, what is left between two is on the far side of the nearer.
 *
 * @param line the road
 */
record LaneLines(Alignment line) implements Scalar {

    /** A lane narrower than this is none yet, or no more. */
    private static final double LANE = 200;

    /**
     * The edges of its lanes {@code s} along it, from the right, the first of them {@code in} by so much and the last
     * {@code wider} out; with none of those between that would leave a lane too narrow to be one.
     */
    List<Double> at(final double s, final double wider, final double in) {
        final List<Double> lines = edges(s);
        if (lines.isEmpty() || wider == 0 && in == 0) {
            return lines;
        }
        final double first = lines.getFirst() - in;
        final double last = lines.getLast() - wider;
        final List<Double> moved = new ArrayList<>(List.of(first));
        lines.subList(1, lines.size() - 1).stream().filter(at -> at < first - LANE && at > last + LANE)
                .forEach(moved::add);
        moved.add(last);
        return moved;
    }

    private List<Double> edges(final double s) {
        final List<Double> lines = new ArrayList<>();
        final List<Strip> strips = line.road().road().strips().listed();
        final Side from = line.road().road().strips().lined();
        double across = from.sign() * line.road().edge(from, s);
        for (int k = 0; k < strips.size(); k++) {
            final int strip = from == Side.RIGHT ? strips.size() - 1 - k : k;
            final double wide = line.road().widths().get(strip).at(s).wide();
            if (strips.get(strip) instanceof Strip.Lane && wide > LANE) {
                if (lines.isEmpty()) {
                    lines.add(across);
                }
                lines.add(across - from.sign() * wide);
            }
            across -= from.sign() * wide;
        }
        return from == Side.RIGHT ? lines : new ArrayList<>(lines.reversed());
    }
}
