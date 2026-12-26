package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * The lanes a road has at a place along it, across from its line: each its left edge and its right, to the right above
 * nothing. In centimetres.
 *
 * @param edges them, left to right
 */
record Lanes(List<double[]> edges) implements Scalar {

    /** How wide a lane is, at least, to be one. */
    private static final double LEAST = 100;

    /** {@code road}'s, {@code s} along it. */
    Lanes(final Worked road, final double s) {
        this(new Across(road, s).lanes());
    }

    int count() {
        return edges.size();
    }

    /** How far across the edge is, toward {@code side}'s other side, of the outermost {@code many} on that side. */
    double inner(final Side side, final int many) {
        final int from = Math.clamp(many, 1, edges.size());
        return side == Side.LEFT ? edges.get(from - 1)[1] : edges.get(edges.size() - from)[0];
    }

    /** A road cut across. */
    private record Across(Worked road, double s) {

        List<double[]> lanes() {
            final List<double[]> lanes = new ArrayList<>();
            double x = -road.edge(Side.LEFT, s);
            for (int k = 0; k < road.widths().size(); k++) {
                final double wide = road.widths().get(k).at(s).wide();
                if (road.road().strips().listed().get(k) instanceof Strip.Lane && wide > LEAST) {
                    lanes.add(new double[] {x, x + wide});
                }
                x += wide;
            }
            return lanes;
        }
    }
}
