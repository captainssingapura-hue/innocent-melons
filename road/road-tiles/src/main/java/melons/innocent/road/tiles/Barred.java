package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

/**
 * A length of barrier as it looks: a steel rail, pressed in two ribs, on posts; or concrete, its foot wider than its
 * top; and where the road is dug into the ground, the wall that holds the ground back behind it.
 *
 * @param barrier it
 */
record Barred(Barrier barrier) implements Scalar {

    /** The rail cut across, its inner face, and its back: so far out and so high each corner. */
    private static final double[][] RAIL = {{8, 44}, {2, 52}, {6, 59.5}, {2, 67}, {8, Barrier.RAIL}};
    private static final double[][] BACK = {{8, Barrier.RAIL}, {8, 44}};
    /** A post: from where to where out, half as wide as it is, and how high. */
    private static final double POST = 8;
    private static final double POST_OUT = 22;
    private static final double POST_HALF = 5;
    private static final double POST_HIGH = 72;
    /** A concrete barrier cut across. */
    private static final double[][] CAST = {{0, 0}, {0, 8}, {12, 32}, {16, Barrier.HIGH}, {Barrier.WIDE, Barrier.HIGH},
        {Barrier.WIDE, 0}};

    void on(final Drawing metal, final Drawing concrete) {
        switch (barrier.type()) {
            case NONE -> { }
            case RAIL -> {
                metal.along(barrier, RAIL);
                metal.along(barrier, BACK);
                post(metal, barrier.one());
            }
            case CONCRETE -> {
                concrete.along(barrier, CAST);
                ended(concrete, barrier.one(), -1);
                ended(concrete, barrier.other(), 1);
            }
        }
        if (barrier.on().dug()) {
            walled(concrete);
        }
    }

    private void post(final Drawing metal, final Row row) {
        final double a = barrier.across(row, POST);
        final double b = barrier.across(row, POST_OUT);
        final double foot = row.up();
        final double head = foot + POST_HIGH;
        final double way = barrier.right() ? 1 : -1;
        final double[] ends = {-POST_HALF, POST_HALF};
        for (final double on : ends) {
            metal.sheet().face(metal.at(row, a, on, foot), metal.at(row, b, on, foot), metal.at(row, b, on, head),
                    metal.at(row, a, on, head), metal.way(row, 0, 0, on));
        }
        metal.sheet().face(metal.at(row, b, ends[0], foot), metal.at(row, b, ends[1], foot),
                metal.at(row, b, ends[1], head), metal.at(row, b, ends[0], head), metal.way(row, way, 0, 0));
        metal.sheet().face(metal.at(row, a, ends[0], foot), metal.at(row, a, ends[1], foot),
                metal.at(row, a, ends[1], head), metal.at(row, a, ends[0], head), metal.way(row, -way, 0, 0));
    }

    /** A concrete one's end, which may be all there is at a nose. */
    private void ended(final Drawing concrete, final Row row, final double on) {
        for (final int[] face : new int[][] {{0, 1, 2, 5}, {2, 3, 4, 5}}) {
            concrete.sheet().face(concrete.at(barrier, row, CAST[face[0]]), concrete.at(barrier, row, CAST[face[1]]),
                    concrete.at(barrier, row, CAST[face[2]]), concrete.at(barrier, row, CAST[face[3]]),
                    concrete.way(row, 0, 0, on));
        }
    }

    /** The wall behind it: up out of the ground, and as high again as a barrier there; or up to a tunnel's roof. */
    private void walled(final Drawing concrete) {
        final Row one = barrier.one();
        final Row other = barrier.other();
        final double way = barrier.right() ? 1 : -1;
        final double near = Barrier.WIDE;
        final double far = 2 * Barrier.WIDE;
        final double topOne = barrier.wall(one);
        final double topOther = barrier.wall(other);
        concrete.wall(one, barrier.across(one, near), one.up(), topOne, other, barrier.across(other, near), other.up(),
                topOther, -way);
        if (barrier.on() == CarrierType.TRENCH) {
            final double foot = barrier.shared() ? barrier.floor() : -Barrier.WIDE;
            concrete.wall(one, barrier.across(one, far), foot, topOne, other, barrier.across(other, far), foot,
                    topOther, way);
            if (barrier.shared() && barrier.apart() / 2 > far) {
                // as far as half way to the other road's, which has the rest
                final double half = barrier.apart() / 2;
                concrete.level(one, Math.min(barrier.across(one, far), barrier.across(one, half)), Math.max(barrier
                        .across(one, far), barrier.across(one, half)), foot, other, Math.min(barrier.across(other, far),
                        barrier.across(other, half)), Math.max(barrier.across(other, far), barrier.across(other, half)),
                        foot, 1);
            }
            concrete.level(one, barrier.across(one, near), barrier.across(one, far), topOne, other,
                    barrier.across(other, near), barrier.across(other, far), topOther, 1);
            for (final double on : new double[] {-1, 1}) {
                final Row row = on < 0 ? one : other;
                concrete.across(row, barrier.across(row, near), barrier.across(row, far), row.up(),
                        barrier.wall(row), on);
            }
        }
    }
}
