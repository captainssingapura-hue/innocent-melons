package com.example.fxsuite.building;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

/**
 * A solid as geometry alone: all that lies between its corners, with no hollow in it. It is asked whether it and an
 * upright box share any room, and whether it takes a whole box in; both are worked out and not felt for. What is
 * found of it for that, its faces and the ways it may be told apart from a box, is found once, when it is first wanted.
 */
final class Hull {

    /** How little two must share to only touch, in centimetres. */
    private static final double TOUCH = 0.01;

    private final List<double[]> corners;
    private final double[] least;
    private final double[] most;
    private final boolean upright;
    private List<double[]> faces;
    private List<double[]> ways;

    /** An upright box. */
    Hull(final double[] least, final double[] most) {
        this.corners = List.of(least, most);
        this.least = least;
        this.most = most;
        this.upright = true;
    }

    /** What lies between {@code corners}, each so far across, up and along. */
    Hull(final List<double[]> corners) {
        this.corners = List.copyOf(corners);
        this.least = to(Math::min);
        this.most = to(Math::max);
        this.upright = ends().size() == 8;
    }

    private double[] to(final DoubleBinaryOperator further) {
        final double[] far = corners.getFirst().clone();
        for (final double[] corner : corners) {
            for (int way = 0; way < 3; way++) {
                far[way] = further.applyAsDouble(far[way], corner[way]);
            }
        }
        return far;
    }

    /** At which ends its corners are: all eight, of an upright box; none, where a corner is at no end some way. */
    private Set<Integer> ends() {
        final Set<Integer> ends = new HashSet<>();
        for (final double[] corner : corners) {
            int end = 0;
            for (int way = 0; way < 3; way++) {
                final boolean far = most[way] - corner[way] <= TOUCH;
                if (!far && corner[way] - least[way] > TOUCH) {
                    return Set.of();
                }
                end = 2 * end + (far ? 1 : 0);
            }
            ends.add(end);
        }
        return ends;
    }

    /** How far it reaches the one way, each way. */
    double[] least() {
        return least;
    }

    /** And the other. */
    double[] most() {
        return most;
    }

    /** Whether the boxes round the two share any room. */
    boolean near(final Hull box) {
        for (int way = 0; way < 3; way++) {
            if (least[way] >= box.most[way] - TOUCH || most[way] <= box.least[way] + TOUCH) {
                return false;
            }
        }
        return true;
    }

    /** Whether it shares any room with the upright {@code box}: more than where the two touch. */
    boolean meets(final Hull box) {
        if (!near(box)) {
            return false;
        }
        if (upright) {
            return true;
        }
        for (final double[] face : faces()) {
            if (middle(face, box) - half(face, box) >= face[3] - TOUCH) {
                return false;
            }
        }
        return ways().stream().noneMatch(way -> parted(way, box));
    }

    /** Whether all of the upright {@code box} is in it. */
    boolean holds(final Hull box) {
        for (int way = 0; way < 3; way++) {
            if (least[way] > box.least[way] + TOUCH || most[way] < box.most[way] - TOUCH) {
                return false;
            }
        }
        return upright || faces().stream().allMatch(face -> middle(face, box) + half(face, box) <= face[3] + TOUCH);
    }

    /** Its faces: for each the way out of it, one long, and how far along that it is. */
    private List<double[]> faces() {
        if (faces == null) {
            final List<double[]> found = new ArrayList<>();
            for (int one = 0; one < corners.size(); one++) {
                for (int other = one + 1; other < corners.size(); other++) {
                    for (int third = other + 1; third < corners.size(); third++) {
                        face(square(less(corners.get(other), corners.get(one)), less(corners.get(third),
                                corners.get(one))), corners.get(one), found);
                    }
                }
            }
            faces = List.copyOf(found);
        }
        return faces;
    }

    /** The flat through {@code corner} square to {@code way}, put with those {@code found} if it is a new face. */
    private void face(final double[] way, final double[] corner, final List<double[]> found) {
        final double size = Math.sqrt(dot(way, way));
        if (size < 1e-6) {
            return;
        }
        for (final int side : new int[] {1, -1}) {
            final double[] out = {side * way[0] / size, side * way[1] / size, side * way[2] / size, 0};
            out[3] = dot(out, corner);
            if (corners.stream().allMatch(any -> dot(out, any) <= out[3] + TOUCH / 10)
                    && found.stream().noneMatch(is -> dot(is, out) > 1 - 1e-9)) {
                found.add(out);
            }
        }
    }

    /** Other ways by which it may be told apart from an upright box: square to an edge of each. */
    private List<double[]> ways() {
        if (ways == null) {
            final List<double[]> found = new ArrayList<>();
            for (int one = 0; one < corners.size(); one++) {
                for (int other = one + 1; other < corners.size(); other++) {
                    final double[] edge = less(corners.get(other), corners.get(one));
                    found.add(new double[] {0, edge[2], -edge[1]});
                    found.add(new double[] {-edge[2], 0, edge[0]});
                    found.add(new double[] {edge[1], -edge[0], 0});
                }
            }
            ways = found.stream().filter(way -> dot(way, way) > 1e-9).toList();
        }
        return ways;
    }

    private boolean parted(final double[] way, final Hull box) {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (final double[] corner : corners) {
            final double far = dot(way, corner);
            low = Math.min(low, far);
            high = Math.max(high, far);
        }
        final double touch = TOUCH * Math.sqrt(dot(way, way));
        final double middle = middle(way, box);
        final double half = half(way, box);
        return middle + half <= low + touch || middle - half >= high - touch;
    }

    /** How far along {@code way} the middle of {@code box} is, and how far to each side of that it reaches. */
    private double middle(final double[] way, final Hull box) {
        return (dot(way, box.least) + dot(way, box.most)) / 2;
    }

    private double half(final double[] way, final Hull box) {
        double half = 0;
        for (int each = 0; each < 3; each++) {
            half += Math.abs(way[each]) * (box.most[each] - box.least[each]) / 2;
        }
        return half;
    }

    private double[] less(final double[] one, final double[] other) {
        return new double[] {one[0] - other[0], one[1] - other[1], one[2] - other[2]};
    }

    private double[] square(final double[] a, final double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private double dot(final double[] a, final double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }
}
