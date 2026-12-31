package melons.innocent.road.tracing;

import java.util.Arrays;

/**
 * A loop gone along in little steps: where it is after each, and how that would move with everything the loop is told
 * by. How far on a place is stays as it is; what is before it moves it.
 */
final class Walked {

    /** How long a step is at most, in centimetres. */
    private static final double STEP = 250;

    private final Loop loop;
    private final int steps;
    /** For every place: how far along it is, where, which way it heads, how sharply it bends, and in which piece. */
    private final double[] along;
    private final double[] x;
    private final double[] z;
    private final double[] heading;
    private final double[] bend;
    private final int[] piece;

    Walked(final Loop loop) {
        this.loop = loop;
        this.steps = loop.anchors().stream().mapToInt(one -> count(one.length())).sum();
        this.along = new double[steps + 1];
        this.x = new double[steps + 1];
        this.z = new double[steps + 1];
        this.heading = new double[steps + 1];
        this.bend = new double[steps + 1];
        this.piece = new int[steps + 1];
        walk();
    }

    private int count(final double length) {
        return (int) Math.max(1, Math.ceil(length / STEP));
    }

    private void walk() {
        x[0] = loop.x();
        z[0] = loop.z();
        heading[0] = loop.heading();
        bend[0] = loop.bend(0);
        int at = 0;
        for (int k = 0; k < loop.anchors().size(); k++) {
            final int many = count(loop.anchors().get(k).length());
            final double step = loop.anchors().get(k).length() / many;
            final double change = (loop.bend(k + 1) - loop.bend(k)) / many;
            for (int j = 0; j < many; j++, at++) {
                piece[at] = k;
                bend[at + 1] = loop.bend(k) + change * (j + 1);
                heading[at + 1] = heading[at] + step * (bend[at] + bend[at + 1]) / 2;
                final double middle = heading[at] + step * (3 * bend[at] + bend[at + 1]) / 8;
                x[at + 1] = x[at] + step * (Math.sin(heading[at]) + 4 * Math.sin(middle) + Math.sin(heading[at + 1]))
                        / 6;
                z[at + 1] = z[at] + step * (Math.cos(heading[at]) + 4 * Math.cos(middle) + Math.cos(heading[at + 1]))
                        / 6;
                along[at + 1] = along[at] + step;
            }
        }
        piece[steps] = loop.anchors().size() - 1;
    }

    int steps() {
        return steps;
    }

    Loop.At at(final int step) {
        return new Loop.At(along[step], x[step], z[step], heading[step], bend[step]);
    }

    /** Where it is so far along it. */
    Loop.At at(final double far) {
        final int step = Math.min(steps - 1, step(far));
        final double on = far - along[step];
        final double sharp = bend[step] + (bend[step + 1] - bend[step]) * on / (along[step + 1] - along[step]);
        final double way = heading[step] + on * (bend[step] + sharp) / 2;
        final double middle = heading[step] + on * (3 * bend[step] + sharp) / 8;
        return new Loop.At(far, x[step] + on * (Math.sin(heading[step]) + 4 * Math.sin(middle) + Math.sin(way)) / 6,
                z[step] + on * (Math.cos(heading[step]) + 4 * Math.cos(middle) + Math.cos(way)) / 6, way, sharp);
    }

    /** The step nearest a place, of those no further than {@code within} from {@code about} along it. */
    int nearest(final double across, final double further, final double about, final double within) {
        int from = Arrays.binarySearch(along, Math.max(0, about - within));
        from = Math.min(steps, from < 0 ? -from - 1 : from);
        int nearest = from;
        double least = Double.POSITIVE_INFINITY;
        for (int k = from; k <= steps && along[k] <= about + within; k++) {
            final double far = Math.hypot(across - x[k], further - z[k]);
            if (far < least) {
                least = far;
                nearest = k;
            }
        }
        return nearest;
    }

    /** The step that is so far along it, or the last before that. */
    int step(final double far) {
        final int at = Arrays.binarySearch(along, far);
        return Math.clamp(at < 0 ? -at - 2 : at, 0, steps);
    }

    /** How every place moves if where it begins does. */
    double[][] shifted(final double across, final double further) {
        final double[][] moved = new double[3][steps + 1];
        Arrays.fill(moved[0], across);
        Arrays.fill(moved[1], further);
        return moved;
    }

    /** And if all of it turns about where it begins, for a radian. */
    double[][] turned() {
        final double[][] moved = new double[3][steps + 1];
        Arrays.fill(moved[2], 1);
        for (int at = 0; at <= steps; at++) {
            moved[0][at] = z[at] - z[0];
            moved[1][at] = x[0] - x[at];
        }
        return moved;
    }

    /**
     * How every place moves across the map, along it and round, for the bend at {@code anchor} being one more.
     */
    double[][] bent(final int anchor) {
        final int many = loop.anchors().size();
        final double[] more = new double[steps + 1];
        double begun = 0;
        int k = 0;
        for (int at = 0; at <= steps; at++) {
            while (k < piece[at]) {
                begun += loop.anchors().get(k++).length();
            }
            final double share = (along[at] - begun) / loop.anchors().get(k).length();
            more[at] = (k == anchor ? 1 - share : 0) + ((k + 1) % many == anchor ? share : 0);
        }
        return moved(more);
    }

    /** And for the piece from {@code anchor} on being one longer: what is after it bends where it did, further on. */
    double[][] longer(final int anchor) {
        final double[] more = new double[steps + 1];
        double begun = 0;
        int k = 0;
        for (int at = 0; at <= steps; at++) {
            while (k < piece[at]) {
                begun += loop.anchors().get(k++).length();
            }
            final double length = loop.anchors().get(k).length();
            final double rate = (loop.bend(k + 1) - loop.bend(k)) / length;
            more[at] = k == anchor ? -rate * (along[at] - begun) / length : k > anchor ? -rate : 0;
        }
        return moved(more);
    }

    /** How the places move, if at each it bends so much more. */
    private double[][] moved(final double[] more) {
        final double[][] moved = new double[3][steps + 1];
        for (int at = 0; at < steps; at++) {
            final double step = along[at + 1] - along[at];
            // a bend may jump where one piece goes on into the next: as it is in this one, to its end
            final double next = piece[at + 1] == piece[at] ? more[at + 1] : 2 * more[at] - (at > 0 && piece[at - 1]
                    == piece[at] ? more[at - 1] : more[at]);
            moved[2][at + 1] = moved[2][at] + step * (more[at] + next) / 2;
            moved[0][at + 1] = moved[0][at] + step * (moved[2][at] * Math.cos(heading[at]) + moved[2][at + 1]
                    * Math.cos(heading[at + 1])) / 2;
            moved[1][at + 1] = moved[1][at] - step * (moved[2][at] * Math.sin(heading[at]) + moved[2][at + 1]
                    * Math.sin(heading[at + 1])) / 2;
        }
        return moved;
    }
}
